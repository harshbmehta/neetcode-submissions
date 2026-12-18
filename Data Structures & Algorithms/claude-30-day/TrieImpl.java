/*

Words inserted: ["app", "apple", "ape", "bat"]

              (root)
              /    \
            'a'    'b'
            /        \
          'p'        'a'
         /   \         \
      'p'*   'e'*      't'*     <-- '*' marks isEndOfWord = true
      /
    'l'
    /
  'e'*


  Use below only when all the letters are lower case
*/

// Invariant:
// 1. Each edge at depth d represents the d-th character of inserted words.
// 2. `isEndOfWord == true` iff the path from `root` to this node spells a complete inserted word.

public class TrieImpl {
    private static class TrieNode {
        TrieNode [] children = new TrieNode[26];
        boolean isEndOfWord;
    }

    TrieNode root = new TrieNode();

    public void insert(String str) {
        TrieNode curr = root;
        for(int i=0;i<str.length();i++) {
            int idx = str.charAt(i) - 'a';
            if(curr.children[idx] == null) {
                curr.children[idx] = new TrieNode();
            }
            curr = curr.children[idx];
        }
        curr.isEndOfWord = true;
    }

    /** Returns true iff the exact word exists in the trie. */
    public boolean search(String str) {
        TrieNode curr = findNode(str);
        return curr != null && curr.isEndOfWord;
    }

    /** Returns true iff any inserted word starts with the given prefix. */
    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    /** Shared helper: walks the character path and returns the landing node (or null). */
    private TrieNode findNode(String str) {
        TrieNode curr = root;
        for(int i=0;i<str.length();i++) {
            int idx = str.charAt(i) - 'a';
            if(curr.children[idx] == null) {
                return null;
            }
            curr = curr.children[idx];
        }
        return curr;
    }

    public static void main(String[] args) {
        TrieImpl trieDemo = new TrieImpl();
        trieDemo.insert("apple");
        trieDemo.insert("bad");
        trieDemo.insert("apps");
        trieDemo.insert("applied");
        System.out.println(trieDemo.search("apple"));
        System.out.println(trieDemo.search("app"));
        System.out.println(trieDemo.search("bad"));
        System.out.println(trieDemo.startsWith("app"));
    }
}
