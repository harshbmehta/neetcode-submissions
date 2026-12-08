import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*

2. Bounded Blocking Queue (ReentrantLock + Two Conditions)
Splitting the single monitor wait-set into two dedicated Condition queues (notFull and notEmpty) eliminates thundering-herd wakeups.


Producers (P1, P2)                                  Consumers (C1, C2)
        │                                                    ▲
        ▼  lock.lockInterruptibly()                          │  lock.lockInterruptibly()
  ┌──────────────────────────────────────────────────────────┴──────────┐
  │                        ReentrantLock (Mutex)                        │
  │                                                                     │
  │  1. If count == capacity:                 2. If count == 0:         │
  │     notFull.await()                          notEmpty.await()       │
  │         │                                        │                  │
  │         ▼                                        ▼                  │
  │  ┌─────────────────────┐                  ┌──────────────────────┐  │
  │  │  notFull Wait Queue │                  │  notEmpty Wait Queue │  │
  │  │    [ P1 ] ─► [ P2 ] │                  │    [ C1 ] ─► [ C2 ]  │  │
  │  └─────────────────────┘                  └──────────────────────┘  │
  │         ▲                                        ▲                  │
  │         │ notFull.signal() (from take)           │ notEmpty.signal()│
  │         └───────── wakes ONLY 1 producer         └── wakes ONLY 1   │
  │                                                      consumer       │
  └─────────────────────────────────────────────────────────────────────┘



Line-by-Line Mechanicslock.
1. lockInterruptibly(): Unlike synchronized (which blocks uninterruptibly while waiting to enter the monitor), lockInterruptibly() lets a thread waiting for the lock abort immediately with InterruptedException during service shutdown.

2. Targeted Signaling (notEmpty.signal() / notFull.signal()):
- put() adds 1 item $\rightarrow$ at most 1 consumer can consume it $\rightarrow$ notEmpty.signal() moves only the head thread from notEmpty's condition queue into the ReentrantLock acquisition queue.
- take() frees 1 slot $\rightarrow$ at most 1 producer can fill it $\rightarrow$ notFull.signal() wakes only 1 producer.
- Performance impact: Under 64 producer/consumer threads, notifyAll() causes 63 wasted context switches per operation; signal() causes zero wasted wakeups.

3. Strict try { ... } finally { lock.unlock(); }: ReentrantLock does not auto-release on exceptions like synchronized, so unlock() must always sit in finally.

*/



public class JavaBoundedQueue<E> {
    
    private final Object[] buffer;
    private int head = 0;
    private int tail = 0;
    private int count = 0;

    ReentrantLock reentrantLock = new ReentrantLock();

    Condition notEmpty = reentrantLock.newCondition();
    Condition notFull = reentrantLock.newCondition();

    JavaBoundedQueue(int capacity) {
        if(capacity <= 0) throw new IllegalArgumentException();

        buffer = new Object[capacity];
    }

    public void produce(E item) throws InterruptedException {
        reentrantLock.lockInterruptibly();
        try {
                while(buffer.length == count) {
                notFull.await();
            }

            buffer[tail] = item;
            tail = (tail + 1)%buffer.length;
            count++;
            notEmpty.signal();
        } finally {
            reentrantLock.unlock();
        }
    }

    public E consume() throws InterruptedException{
        reentrantLock.lockInterruptibly();
        try {
            while(count == 0) {
                notEmpty.await();
            }

            E item = (E)buffer[head];
            buffer[head] = null;
            head = (head+1)%buffer.length;
            count--;
            notFull.signal();
            return item;
        } finally {
            reentrantLock.unlock();
        }
    }

    public int size() {
        reentrantLock.lock();
        try {
            return count;
        } finally {
            reentrantLock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        JavaBoundedQueue<String> queue = new JavaBoundedQueue<>(4);
        CountDownLatch latch = new CountDownLatch(20);

        for(int i=0; i<10; i++) {
            final int itemNumber = i;
            Thread.ofVirtual().name("Producer - " + itemNumber)
            .start(() -> {
                try {
                    String item = "Producer - " + itemNumber;
                    queue.produce(item);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                latch.countDown();
            });
        }

        for(int i=0; i<10; i++) {
            Thread.ofVirtual().name("Consumer - " + i)
            .start(() -> {
                try {
                    String item = queue.consume();
                    System.out.println(Thread.currentThread().getName() + " consumed: " + item);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                latch.countDown();
            });
        }

        latch.await();
    }
}
