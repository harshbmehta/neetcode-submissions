/**
 * Strategy 2: fixed circular array of buckets, one per second of the window (index = timestamp % window).
 * Each bucket remembers which second it currently holds, so an old second is detected and reset lazily.
 * Thread-safe (one lock). Tolerates hits that arrive slightly out of order inside the window.
 *
 * hit: O(1) | getHits: O(windowSeconds) | memory: O(windowSeconds), fixed.
 * Contract: query times move forward. A hit older than what its bucket already holds
 * (at least one full window behind the newest data) is dropped, because it could never count again.
 */

import java.util.Arrays;

/**
 * Counts hits in a sliding time window. Timestamps are whole seconds.
 * A query at time t counts hits in the half-open window (t - windowSeconds, t].
 * With the default 300 seconds, a hit at second 1 still counts at t = 300 and expires at t = 301.
 */
public interface HitCounter {

    /** Records one hit at the given second. */
    void hit(int timestamp);

    /** Returns the number of hits in (timestamp - windowSeconds, timestamp]. */
    int getHits(int timestamp);
}

final class BucketHitCounter implements HitCounter {
    private final int window;
    private final int[] second; // which second each bucket currently holds
    private final int[] hits;   // hits recorded for that second

    BucketHitCounter() { this(300); }

    BucketHitCounter(int windowSeconds) {
        if (windowSeconds <= 0) throw new IllegalArgumentException("window must be positive");
        this.window = windowSeconds;
        this.second = new int[windowSeconds];
        this.hits = new int[windowSeconds];
        Arrays.fill(second, Integer.MIN_VALUE);                    // MIN_VALUE means "empty bucket"
    }

    @Override
    public synchronized void hit(int timestamp) {
        requireNonNegative(timestamp);
        int i = timestamp % window;
        if (second[i] == timestamp) {                              // bucket already holds this second
            hits[i]++;
        } else if (second[i] < timestamp) {                        // bucket holds an older second: reuse it
            second[i] = timestamp;
            hits[i] = 1;
        }                                                          // else: bucket holds a newer second, drop this stale hit
    }

    @Override
    public synchronized int getHits(int timestamp) {
        requireNonNegative(timestamp);
        int total = 0;
        for (int i = 0; i < window; i++) {
            if (second[i] > timestamp - window && second[i] <= timestamp) {
                total += hits[i];
            }
        }
        return total;
    }

    private static void requireNonNegative(int timestamp) {
        if (timestamp < 0) throw new IllegalArgumentException("timestamp must be >= 0");
    }
}