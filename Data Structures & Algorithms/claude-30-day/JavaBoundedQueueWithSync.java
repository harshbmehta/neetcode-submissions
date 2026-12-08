/*

Producers (P1, P2)                               Consumers (C1, C2)
        │                                                 ▲
        ▼  synchronized(this)                             │  synchronized(this)
  ┌───────────────────────────────────────────────────────┴─────────┐
  │                    INTRINSIC OBJECT MONITOR                     │
  │                                                                 │
  │   Circular Buffer (capacity = 4, count = 2)                     │
  │   ┌───────┬───────┬───────┬───────┐                             │
  │   │  null │  "A"  │  "B"  │  null │                             │
  │   └───────┴───────┴───────┴───────┘                             │
  │      ▲       ▲               ▲                                  │
  │   (next)   head=1          tail=3  ──► wraps via (tail + 1) % 4 │
  │                                                                 │
  │   ┌─────────────────────────────────────────────────────────┐   │
  │   │  SINGLE SHARED WAIT-SET (Producers & Consumers mixed!)   │   │
  │   │  [ P1 (waiting: full) , C2 (waiting: empty) , ... ]     │   │
  │   └─────────────────────────────────────────────────────────┘   │
  └─────────────────────────────────────────────────────────────────┘


 1. Circular Buffer Indexing ($O(1)$ time, $O(1)$ extra space):
  - tail always points to the next open slot for insertion (buffer[tail] = item; tail = (tail + 1) % capacity;).
  - head always points to the oldest unread item for removal (item = buffer[head]; buffer[head] = null; head = (head + 1) % capacity;).
  - Setting buffer[head] = null prevents object loitering—without it, popped references stay reachable in the underlying array until overwritten, blocking garbage collection.
  
  2. Why while (count == buffer.length) Instead of if:
  - Spurious wakeups: The JVM/OS can wake a waiting thread without a notifyAll() call.
  - Lock-stealing race: When C1 removes an item and calls notifyAll(), P1 wakes up and enters the monitor entry queue—but a brand-new producer P3 might acquire the lock before P1 and fill the lone slot. Re-checking while (count == buffer.length) forces P1 back to wait() instead of overwriting an unconsumed item.
  
  3. Why notifyAll() Instead of notify() (Deadlock Scenario):
  - Suppose capacity is 1 (currently full), and P1 and P2 are both waiting in the shared wait-set.
  - C1 takes the item (count becomes 0) and calls notify(), waking P1.
  - Before P1 runs, C2 tries take(), sees count == 0, and enters the wait-set.
  - P1 inserts an item (count becomes 1) and calls notify(). Because producers and consumers share one wait-set, notify() can pick P2 instead of C2! P2 sees count == 1 and goes back to wait(), leaving C2 asleep forever (lost signal deadlock). notifyAll() wakes everyone so C2 is guaranteed to run.

*/

import java.time.Duration;

public class JavaBoundedQueueWithSync<E> {

    private final Object[] buffer;  
    private int head = 0;
    private int tail = 0;
    private int count =0;

    JavaBoundedQueueWithSync(int capacity) {
        if(capacity<=0) {
            throw new IllegalArgumentException();
        }

        buffer = new Object[capacity];
    }

    public synchronized void produce(E item) throws InterruptedException{
        if(item == null) return;
        // Invariant: wait while full; re-check predicate upon every wakeup
        while(buffer.length == count) {
            wait();
        }

        buffer[tail] = item;
        tail = (tail + 1) % buffer.length;
        count++;
        // Must wake all threads because producers and consumers share one wait-set
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    public synchronized E consume() throws InterruptedException{
        // Invariant: wait while empty; re-check predicate upon every wakeup
        while(count == 0) {
            wait();
        }

        E item = (E) buffer[head];
        buffer[head] = null; // Prevent loitering / allow GC
        head = (head + 1) % buffer.length; // circular buffer queue
        count--;
        notifyAll();

        return item;
    }

    public synchronized int size() {
        return count;
    }

    public static void main(String[] args) throws InterruptedException {
        JavaBoundedQueueWithSync<String> queue = new JavaBoundedQueueWithSync<>(4);

        for(int i=0; i<10; i++) {
            final int itemNumber = i;
            Thread.ofVirtual().name("Producer - " + itemNumber)
            .start(() -> {
                try {
                    String item = "Producer - " + itemNumber;
                    queue.produce(item);
                    System.out.println(Thread.currentThread().getName() + " produced: " + item);
                } catch (InterruptedException e) {}
            });

            Thread.ofVirtual().name("Consumer - " + itemNumber)
            .start(() -> {
                try {
                    String item = queue.consume();
                    System.out.println(Thread.currentThread().getName() + " consumed: " + item);
                } catch (InterruptedException e) {}
            });
        }

        Thread.sleep(Duration.ofSeconds(3));
    }
}
