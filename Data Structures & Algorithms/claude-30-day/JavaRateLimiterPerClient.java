import java.time.Duration;
import java.util.Objects;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 
 * Instead of running a background timer thread that wakes up every millisecond to add tokens, this implementation computes accrued tokens lazily on demand using monotonic hardware timestamps
 * 
 * 
 * Capacity = 5 tokens | Refill Rate = 2 tokens / sec (0.002 tokens / ms)

  Tokens
    5 ┼ ● (t=0s: starts full = 5)
    4 ┼  ╲
    3 ┼   ╲  tryAcquire(3) -> TRUE (5 - 3 = 2 left)
    2 ┼    ●───────────────────────● (t=1.0s: +2 tokens accrued -> 4)
    1 ┼                             ╲  tryAcquire(4) -> TRUE (4 - 4 = 0 left)
    0 ┼─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ●─────────● (t=1.2s: +0.4 tokens -> 0.4 < 1 -> FALSE!)
      └─┬───────────┬───────────────┬─────────┬──► Time (System.nanoTime())
       t=0s       t=0.2s          t=1.0s    t=1.2s



       Detailed Mechanics & Subtle Edge Cases
       
       1. System.nanoTime() vs. System.currentTimeMillis():
       - currentTimeMillis() tracks wall-clock time, which can jump backward or forward when NTP syncs the system clock. A backward jump would make elapsed < 0 and freeze token generation.
       - System.nanoTime() is strictly monotonic—it measures elapsed CPU/hardware ticks since an arbitrary origin, making now - lastRefillNanos immune to clock skew.
       
       2. Continuous Fractional Accumulation (double availableTokens):
       - Suppose your rate is 10 tokens/sec and requests arrive every 10ms.
       - Integer arithmetic ((10_000_000 ns * 10) / 1_000_000_000 = 0) would truncate every 10ms delta to 0 tokens and starve traffic permanently!
       - Storing double availableTokens preserves fractional progress (+0.1 tokens every 10ms), unlocking a full 1.0 token on the 10th tick.
       
       3. Bounded Blocking Wait (awaitNanos):
       - In tryAcquire(permits, timeout, unit), if availableTokens < permits, we calculate the exact nanoseconds needed for the missing fraction:
       {nanosNeeded} = ceil{{permits} - {availableTokens}}{{refillTokensPerNano}}ceil
       
       - We sleep for Math.min(nanosRemaining, nanosNeeded) via tokensAvailable.awaitNanos(sleepNanos), which atomically releases lock while sleeping so other threads can still call non-blocking tryAcquire() without waiting behind the sleeping thread.
 *
 * Per Client Request Id
 * 
 * 
 * Request(clientId = "user-42", permits = 1)
         │
         ▼
  ┌─────────────────────────────────────────────────────────────────────┐
  │  ConcurrentHashMap<String, ClientBucket> buckets                    │
  │                                                                     │
  │   "user-10" ──► [ ClientBucket: lock_10 | tokens=4.2 | lastSeen ]   │
  │   "user-42" ──► [ ClientBucket: lock_42 | tokens=1.0 | lastSeen ] ◄─┼── Acquires ONLY lock_42!
  │   "user-99" ──► [ ClientBucket: lock_99 | tokens=5.0 | lastSeen ]   │   ("user-10" & "user-99" run in parallel)
  └─────────────────────────────────────────────────────────────────────┘
         │
         ▼ (Periodic lightweight sweep every N requests)
  Evict idle buckets where (now - lastAccessNanos) > idleTtlNanos
  (using atomic buckets.remove(key, bucket) so active replacements are never deleted!)
 * 
 * 
 * Why we use Condition
 * 
 * 
 * Thread A (blocking tryAcquire, needs 200ms)          Thread B (non-blocking tryAcquire)
  ───────────────────────────────────────────          ──────────────────────────────────
  1. Acquires bucket.lock
  2. Sees availableTokens < permits
  3. Calls tokensAvailable.awaitNanos(200ms)
     ├── Atomically RELEASES bucket.lock ─────────────► 4. Acquires bucket.lock immediately!
     └── Parks in tokensAvailable wait-set              5. Sees tokens < permits -> returns false (0ms wait)
         ... (200ms elapses) ...                        6. Releases bucket.lock
  7. Timer expires -> re-acquires bucket.lock
  8. Calls refill() -> tokens >= permits -> returns true!
  9. Releases bucket.lock
 * 
 * 
 */

public class JavaRateLimiterPerClient {

    private static final int CLEANUP_INTERVAL_OPS = 1024;

    private final double capacity;
    private final double refillTokensPerNano;
    private final long idleTtlNanos;

    private final ConcurrentHashMap<String, ClientBucket> tokenMap = new ConcurrentHashMap<>();
    private AtomicInteger atomicInt = new AtomicInteger(0);

    JavaRateLimiterPerClient(double capacity, double refillTokensPerSecond, Duration idleTtl) {
        if (capacity <= 0 || refillTokensPerSecond <= 0) {
            throw new IllegalArgumentException("Capacity and refill rate must be > 0");
        }
        Objects.requireNonNull(idleTtl, "idleTtl must not be null");
        if (idleTtl.isNegative() || idleTtl.isZero()) {
            throw new IllegalArgumentException("idleTtl must be > 0");
        }

        this.capacity = capacity;
        this.refillTokensPerNano = refillTokensPerSecond/1_000_000_000.0;
        this.idleTtlNanos = idleTtl.toNanos();
    }

    /**
     * Non-blocking check for the given clientId.
     */
    public boolean tryAcquire(String clientId, int permits) {
        validateRequest(clientId, permits);
        maybeEvictIdleBuckets();

        while (true) {
            ClientBucket bucket = getOrCreateBucket(clientId);
            bucket.lock.lock();
            try {
                if (bucket.evicted) {
                    continue; // Raced with eviction; re-fetch active bucket
                }
                bucket.refill(capacity, refillTokensPerNano);
                if (bucket.availableTokens >= permits) {
                    bucket.availableTokens -= permits;
                    return true;
                }
                return false;
            } finally {
                bucket.lock.unlock();
            }
        }
    }


    /**
     * Bounded blocking acquire for the given clientId.
     */
    public boolean tryAcquire(String clientId, int permits, long timeout, TimeUnit unit)
            throws InterruptedException {
        validateRequest(clientId, permits);
        Objects.requireNonNull(unit, "unit must not be null");
        maybeEvictIdleBuckets();

        long nanosRemaining = unit.toNanos(timeout);

        while (true) {
            ClientBucket bucket = getOrCreateBucket(clientId);
            bucket.lock.lockInterruptibly();
            try {
                if (bucket.evicted) {
                    continue; // Raced with eviction; re-fetch active bucket
                }

                while (true) {
                    bucket.refill(capacity, refillTokensPerNano);
                    if (bucket.availableTokens >= permits) {
                        bucket.availableTokens -= permits;
                        return true;
                    }
                    if (nanosRemaining <= 0L) {
                        return false;
                    }

                    double missingTokens = permits - bucket.availableTokens;
                    long nanosNeeded = (long) Math.ceil(missingTokens / refillTokensPerNano);
                    long sleepNanos = Math.min(nanosRemaining, nanosNeeded);

                    long elapsed = sleepNanos - bucket.tokensAvailable.awaitNanos(sleepNanos);
                    nanosRemaining -= Math.max(0L, elapsed);

                    if (bucket.evicted) {
                        break; // Re-acquire fresh bucket in outer loop
                    }
                }
            } finally {
                bucket.lock.unlock();
            }
        }
    }

    /**
     * Amortized O(1) background-free sweep to prevent unbounded map growth from one-off clients.
     */
    private void maybeEvictIdleBuckets() {
        if ((atomicInt.incrementAndGet() & (CLEANUP_INTERVAL_OPS - 1)) != 0) {
            return;
        }
        long now = System.nanoTime();
        for (Map.Entry<String, ClientBucket> entry : tokenMap.entrySet()) {
            ClientBucket bucket = entry.getValue();
            if (bucket.lock.tryLock()) {
                try {
                    if (!bucket.evicted && (now - bucket.lastRefillNanos) >= idleTtlNanos) {
                        bucket.evicted = true;
                        tokenMap.remove(entry.getKey(), bucket);
                    }
                } finally {
                    bucket.lock.unlock();
                }
            }
        }
    }

    private void validateRequest(String clientId, int permits) {
        Objects.requireNonNull(clientId, "clientId must not be null");
        if (permits <= 0 || permits > capacity) {
            throw new IllegalArgumentException("Invalid permit request: " + permits);
        }
    }

    public int activeClientCount() {
        return tokenMap.size();
    }

    private ClientBucket getOrCreateBucket(String clientId) {
        return tokenMap.computeIfAbsent(
                clientId,
                id -> new ClientBucket(capacity, System.nanoTime())
        );
    }


    class ClientBucket {
        private double availableTokens;
        private long lastRefillNanos;
        boolean evicted = false;

        private final ReentrantLock lock = new ReentrantLock();
        private final Condition tokensAvailable = lock.newCondition();

        ClientBucket(double bucketSize, long lastRefillNanos) {
            this.availableTokens = bucketSize;
            this.lastRefillNanos = lastRefillNanos;
        }

        private void refill(double capacity, double refillTokensPerNano) {
            long nowNano = System.nanoTime();
            long elapsedNano = nowNano - lastRefillNanos;
            if(elapsedNano > 0L) {
                double generatedTokens = elapsedNano * refillTokensPerNano;
                availableTokens = Math.min(capacity, availableTokens + generatedTokens);
                lastRefillNanos = nowNano;
            }
            
        }
    }

    // =========================================================================
    // Test Suite
    // =========================================================================
    public static void main(String[] args) throws Exception {
        testBurstAndDepletion();
        testRefillOverTime();
        testPerClientIsolation();
        testBlockingAcquireSuccessAndTimeout();
        testConcurrentThreadSafety();
        testIdleBucketEviction();
        System.out.println("\nALL RATE LIMITER TESTS PASSED!");
    }

    private static void testBurstAndDepletion() {
        // Capacity = 3 tokens, refill = 1 token/sec
        var limiter = new JavaRateLimiterPerClient(3, 1.0, Duration.ofMinutes(5));

        assertTrue(limiter.tryAcquire("client-1", 1), "1st token should succeed");
        assertTrue(limiter.tryAcquire("client-1", 2), "2nd+3rd tokens should succeed");
        assertTrue(!limiter.tryAcquire("client-1", 1), "4th token should fail immediately");
        System.out.println("[PASS] Test 1: Burst & Depletion");
    }

    private static void testRefillOverTime() throws InterruptedException {
        // Capacity = 5 tokens, refill = 10 tokens/sec (1 token every 100ms)
        var limiter = new JavaRateLimiterPerClient(5, 10.0, Duration.ofMinutes(5));

        assertTrue(limiter.tryAcquire("client-1", 5), "Drain full burst of 5");
        assertTrue(!limiter.tryAcquire("client-1", 1), "Empty bucket rejects immediately");

        Thread.sleep(250); // ~2.5 tokens should accrue
        assertTrue(limiter.tryAcquire("client-1", 2), "2 tokens refilled after 250ms");
        assertTrue(!limiter.tryAcquire("client-1", 1), "3rd token not yet available");
        System.out.println("[PASS] Test 2: Refill Over Time");
    }

    private static void testPerClientIsolation() {
        var limiter = new JavaRateLimiterPerClient(2, 1.0, Duration.ofMinutes(5));

        assertTrue(limiter.tryAcquire("client-A", 2), "Client A drains its bucket");
        assertTrue(!limiter.tryAcquire("client-A", 1), "Client A is throttled");
        assertTrue(limiter.tryAcquire("client-B", 2), "Client B still has full independent bucket");
        assertEquals(2, limiter.activeClientCount(), "Both clients tracked independently");
        System.out.println("[PASS] Test 3: Per-Client Isolation");
    }

    private static void testBlockingAcquireSuccessAndTimeout() throws InterruptedException {
        // Capacity = 2, refill = 5 tokens/sec (1 token every 200ms)
        var limiter = new JavaRateLimiterPerClient(2, 5.0, Duration.ofMinutes(5));
        assertTrue(limiter.tryAcquire("client-1", 2), "Drain initial 2 tokens");

        // Timeout too short (50ms < 200ms needed for 1 token) -> should fail
        boolean shortWait = limiter.tryAcquire("client-1", 1, 50, TimeUnit.MILLISECONDS);
        assertTrue(!shortWait, "Blocking acquire should time out when timeout < refill time");

        // Timeout sufficient (300ms > 200ms needed for 1 token) -> should succeed
        boolean longWait = limiter.tryAcquire("client-1", 1, 300, TimeUnit.MILLISECONDS);
        assertTrue(longWait, "Blocking acquire should succeed once token refills");
        System.out.println("[PASS] Test 4: Blocking Acquire (Timeout & Success)");
    }

    private static void testConcurrentThreadSafety() throws InterruptedException {
        // Capacity = 10, very slow refill (0.01/sec) so no tokens regenerate during burst
        var limiter = new JavaRateLimiterPerClient(10, 0.01, Duration.ofMinutes(5));
        int threads = 25;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        AtomicInteger granted = new AtomicInteger(0);

        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    try {
                        startGate.await();
                        if (limiter.tryAcquire("hot-client", 1)) {
                            granted.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown(); // Release all 25 threads simultaneously
            doneGate.await();
        }

        assertEquals(10, granted.get(), "Exactly 10 of 25 concurrent requests must succeed");
        System.out.println("[PASS] Test 5: High-Concurrency Thread Safety (10/25 granted)");
    }

    private static void testIdleBucketEviction() throws InterruptedException {
        // Very short 50ms idle TTL
        var limiter = new JavaRateLimiterPerClient(5, 1.0, Duration.ofMillis(50));

        assertTrue(limiter.tryAcquire("ephemeral-1", 1), "Create ephemeral-1");
        assertTrue(limiter.tryAcquire("ephemeral-2", 1), "Create ephemeral-2");
        assertEquals(2, limiter.activeClientCount(), "2 active buckets before TTL");

        Thread.sleep(80); // Wait past 50ms idle TTL

        // Trigger the 1024th operation sweep on a new client
        for (int i = 0; i < CLEANUP_INTERVAL_OPS; i++) {
            limiter.tryAcquire("active-client", 1);
            // Reset tokens indirectly by using unique or high capacity; here just triggering counter
            if (i % 4 == 0) {
                Thread.sleep(1);
            }
        }

        assertEquals(1, limiter.activeClientCount(), "Idle buckets evicted; only active-client remains");
        System.out.println("[PASS] Test 6: Idle Bucket Eviction");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }
}
