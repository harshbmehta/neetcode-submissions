import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

// Invariant:
// 1. Every cached key exists in `keyToNode` and belongs to the exact doubly linked list
//    `freqToList.get(node.freq)` ordered from LRU (`head.next`) to MRU (`tail.prev`).
// 2. When `keyToNode.size() > 0`, `minFreq` equals the smallest `freq` of any node currently
//    in the cache, and `freqToList.get(minFreq)` is guaranteed non-empty.
public class LFUCache {

    private final int capacity;
    private int minFreq;
    private final Map<Integer, Node> keyToNode;
    private final Map<Integer, DoublyLinkedList> freqToList;
    private final ReentrantLock lock = new ReentrantLock();

    public LFUCache(int capacity) {
        this.capacity = capacity;
        this.minFreq = 0;
        this.keyToNode = new HashMap<>(Math.max(0, capacity));
        this.freqToList = new HashMap<>();
    }

    public int get(int key) {
        if (capacity <= 0) {
            return -1;
        }
        lock.lock();
        try {
            Node node = keyToNode.get(key);
            if (node == null) {
                return -1;
            }
            promoteFrequency(node);
            return node.val;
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
            Node existing = keyToNode.get(key);
            if (existing != null) {
                existing.val = value;
                promoteFrequency(existing);
                return;
            }

            if (keyToNode.size() == capacity) {
                DoublyLinkedList minList = freqToList.get(minFreq);
                Node lfuAndLru = minList.removeFirst(); // Oldest node in minFreq bucket
                keyToNode.remove(lfuAndLru.key);
                if (minList.isEmpty()) {
                    freqToList.remove(minFreq);
                }
            }

            Node newNode = new Node(key, value);
            keyToNode.put(key, newNode);
            freqToList.computeIfAbsent(1, f -> new DoublyLinkedList()).addLast(newNode);
            minFreq = 1;
        } finally {
            lock.unlock();
        }
    }

    private void promoteFrequency(Node node) {
        int oldFreq = node.freq;
        DoublyLinkedList oldList = freqToList.get(oldFreq);
        oldList.remove(node);

        if (oldList.isEmpty()) {
            freqToList.remove(oldFreq);
            if (oldFreq == minFreq) {
                minFreq++;
            }
        }

        node.freq = oldFreq + 1;
        freqToList.computeIfAbsent(node.freq, f -> new DoublyLinkedList()).addLast(node);
    }

    private static final class Node {
        private final int key;
        private int val;
        private int freq;
        private Node prev;
        private Node next;

        Node(int key, int val) {
            this.key = key;
            this.val = val;
            this.freq = 1;
        }
    }

    private static final class DoublyLinkedList {
        private final Node head = new Node(-1, -1); // LRU sentinel
        private final Node tail = new Node(-1, -1); // MRU sentinel
        private int size = 0;

        DoublyLinkedList() {
            head.next = tail;
            tail.prev = head;
        }

        void addLast(Node node) {
            Node prevMru = tail.prev;
            prevMru.next = node;
            node.prev = prevMru;
            node.next = tail;
            tail.prev = node;
            size++;
        }

        void remove(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            size--;
        }

        Node removeFirst() {
            if (isEmpty()) {
                return null;
            }
            Node lru = head.next;
            remove(lru);
            return lru;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    public static void main(String[] args) {
        LFUCache cache = new LFUCache(2);
        cache.put(1, 10);              // freq(1)=1, minFreq=1
        cache.put(2, 20);              // freq(2)=1, minFreq=1
        assert cache.get(1) == 10;     // freq(1)->2; freq=1 list still has [2], minFreq stays 1
        cache.put(3, 30);              // Evicts key 2 (freq=1); inserts 3 (freq=1), minFreq=1
        assert cache.get(2) == -1;     // Key 2 evicted
        assert cache.get(3) == 30;     // freq(3)->2; freq=1 list now empty -> minFreq becomes 2!
        cache.put(4, 40);              // Tie at minFreq=2 between key 1 (older) and key 3 (newer) -> evicts key 1!
        assert cache.get(1) == -1;     // Key 1 evicted (LRU tie-breaker within freq=2)
        assert cache.get(3) == 30;
        assert cache.get(4) == 40;
        System.out.println("All LFU Cache tests passed!");
    }
}