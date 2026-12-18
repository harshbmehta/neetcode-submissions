import java.util.*;

public class TrieTopKUsingCached {
    Map<String, Integer> wordMap = new HashMap<>();
    int topk;

    public static final class TrieNode {
        TrieNode[] children = new TrieNode[26];
        List<String> topWords = new ArrayList<>();
    }

    Comparator<String> comparator = Comparator
            .comparingInt((String a) -> wordMap.getOrDefault(a, 0))
            .reversed()
            .thenComparing(Comparator.naturalOrder());

    private final TrieNode root = new TrieNode();

    public TrieTopKUsingCached(int maxK) {
        this.topk = maxK;
    }

    public void insert(String str, int diffFreq) {
        wordMap.merge(str, diffFreq, Integer::sum)
    }
}
