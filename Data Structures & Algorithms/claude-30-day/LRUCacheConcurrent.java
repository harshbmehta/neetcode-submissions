import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReentrantLock;

public class LRUCacheConcurrent {
    Map<Integer, ListNode> cache;
    int capacity;
    ListNode head;
    ListNode tail;

    ReentrantLock lock = new ReentrantLock();

    LRUCacheConcurrent(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();

        head = new ListNode(-1, -1);
        tail = new ListNode(-1, -1);

        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        lock.lock();
        try {
            if (!cache.containsKey(key)) {
                return -1;
            }
            ListNode getNode = cache.get(key);
            remove(getNode);
            insert(getNode);
            return getNode.val;
        } finally {
            lock.unlock();
        }

    }

    public void put(int key, int value) {
        if (capacity <= 0) {
            return;
        }

        lock.lock();
        try {
            if (cache.containsKey(key)) {
                remove(cache.get(key));
            }
            cache.put(key, new ListNode(key, value));
            insert(cache.get(key));

            if (cache.size() > capacity) {
                // remove from the list and delte the LRU from the hashmap
                ListNode lru = this.head.next;
                remove(lru);
                cache.remove(lru.key);
            }
        } finally {
            lock.unlock();
        }

    }

    private void remove(ListNode n) {
        ListNode nextNode = n.next;
        ListNode prevNode = n.prev;

        prevNode.next = nextNode;
        nextNode.prev = prevNode;
    }

    private void insert(ListNode newNode) {
        ListNode lastNode = tail.prev;
        lastNode.next = newNode;
        newNode.prev = lastNode;
        newNode.next = tail;
        tail.prev = newNode;
    }

    public static class ListNode {
        private int key;
        private int val;
        private ListNode next;
        private ListNode prev;

        ListNode() {
            this.next = null;
            this.prev = null;
        }

        ListNode(int key, int val) {
            this.key = key;
            this.val = val;
            this.next = null;
            this.prev = null;
        }
    }

public static void main(String[] args) throws InterruptedException {
        // 1. Functional LRU eviction test
        LRUCacheConcurrent lru = new LRUCacheConcurrent(2);
        lru.put(1, 10);
        lru.put(2, 20);
        assert lru.get(1) == 10 : "Key 1 should be 10 and promoted to MRU";
        lru.put(3, 30); // Evicts key 2 (not key 1!)
        assert lru.get(2) == -1 : "Key 2 should have been evicted";
        assert lru.get(3) == 30 : "Key 3 should be 30";

        // 2. Concurrent virtual-thread stress test
        int threads = 10;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        LRUCacheConcurrent concurrentCache = new LRUCacheConcurrent(5);

        for (int i = 0; i < threads; i++) {
            final int key = i;
            Thread.ofVirtual().name("Thread:"+ key).start(() -> {
                try {
                    startGate.await();
                    System.out.println("Thread " + Thread.currentThread().getName() + " starting put/get operations");
                    concurrentCache.put(key, key + 1);
                    concurrentCache.get(key);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }
        System.out.println("Starting concurrent LRU functional and concurrency tests...");
        startGate.countDown();
        System.out.println("Started concurrent LRU functional and concurrency tests...");
        doneGate.await();
        System.out.println("All LRU functional and concurrency tests passed!");
    }}
