/*
Strategy: DFS on Trie, keeping track of the top K elements in a min-heap.
How it works: Store int frequency on terminal nodes (isEndOfWord). On query, walk to prefix node, DFS all completions in that subtree, and maintain a PriorityQueue of size $k$ (evicting lowest frequency / lexicographically larger words).
Complexity: O(L) to walk prefix, O(M log K) to DFS M completions and maintain min-heap of size K.
Best when: Memory is tight, $K$ is small, or words update constantly with huge prefixes. 

WRITE-HEAVY TRIE


2. Approach A: Subtree DFS + Min-Heap (Clean Baseline)
- Start with this in a coding interview—it requires zero extra per-node cache memory and handles arbitrary k dynamically at query time:

-- Walk down prefix in $O(L)$ time to find prefixNode. If null, return List.of().
-- Run a DFS from prefixNode using a mutable StringBuilder (remembering to backtrack sb.deleteCharAt(sb.length() - 1)).
-- Whenever node.frequency > 0, offer (word, node.frequency) to a Min-Heap ordered by worst candidate first (lowest frequency, breaking ties by reverse lexicographical order b.word.compareTo(a.word)). If minHeap.size() > k, poll() out the weakest candidate.
-- Pop from minHeap and reverse the list so the highest-frequency word comes first.

*/

import java.util.*;

public class TrieTopKSubtreeDFS {
    public static final class TrieNode {
        TrieNode[] children = new TrieNode[26];
        int frequency; // > 0 marks end of a valid word
    }

    TrieNode root = new TrieNode();

    record WordFreq(String word, int freq) {
    }

    /** Inserts or increments the frequency of a lowercase word in O(L) time. */
    public void insert(String str, int deltaFreq) {
        TrieNode curr = root;
        for (int i = 0; i < str.length(); i++) {
            int idx = str.charAt(i) - 'a';
            if (curr.children[idx] == null) {
                curr.children[idx] = new TrieNode();
            }
            curr = curr.children[idx];
        }
        curr.frequency += deltaFreq;
    }

    /**
     * Returns up to k most frequent words matching prefix (ties broken
     * lexicographically).
     */
    public List<String> topK(String prefix, int k) {
        if (k <= 0 || prefix == null) {
            return List.of();
        }
        TrieNode curr = root;
        for (int i = 0; i < prefix.length(); i++) {
            int idx = prefix.charAt(i) - 'a';
            if (curr.children[idx] == null) {
                return List.of();
            }
            curr = curr.children[idx];
        }

        // Min-heap keeps the "weakest" of the top-k at peek() for O(1) eviction
        PriorityQueue<WordFreq> topKPriorityQueue = new PriorityQueue<>(k + 1, (a, b) -> {
            if (a.freq != b.freq) {
                return Integer.compare(a.freq, b.freq); // Lower frequency evicted first
            }
            return b.word.compareTo(a.word); // Lexicographically larger evicted first
        });

        StringBuilder path = new StringBuilder(prefix);
        dfsCollect(curr, path, k, topKPriorityQueue);

        List<String> result = new ArrayList<>(topKPriorityQueue.size());
        while (!topKPriorityQueue.isEmpty()) {
            result.add(topKPriorityQueue.poll().word);
        }
        Collections.reverse(result);
        return result;
    }

    private void dfsCollect(TrieNode curr, StringBuilder path, int k, PriorityQueue<WordFreq> pque) {
        if (curr.frequency > 0) {
            pque.offer(new WordFreq(path.toString(), curr.frequency));
            if (pque.size() > k) {
                pque.poll();
            }
        }

        for (int i = 0; i < 26; i++) {
            if (curr.children[i] != null) {
                path.append((char) (i + 'a'));
                dfsCollect(curr.children[i], path, k, pque);
                path.deleteCharAt(path.length() - 1);
            }
        }
    }

    public static void main(String[] args) {
        TrieTopKSubtreeDFS trieDemo = new TrieTopKSubtreeDFS();
        trieDemo.insert("apple", 1);
        trieDemo.insert("ape", 1);
        trieDemo.insert("apple", 1);
        trieDemo.insert("application", 1);
        trieDemo.insert("appl", 1);
        trieDemo.insert("bad", 1);
        trieDemo.insert("apps", 1);
        trieDemo.insert("applied", 1);
        System.out.println(trieDemo.topK("ap", 10));
        System.out.println(trieDemo.topK("app", 1));
        trieDemo.insert("application", 20);
        System.out.println(trieDemo.topK("bad", 3));
        System.out.println(trieDemo.topK("app", 1));
    }

}
