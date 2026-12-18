/*
Depth 0 (open=0, close=0)                ""
                                           │  (only '(' allowed since close == open)
  Depth 1 (open=1, close=0)               "("
                                     /           \
  Depth 2 (open=2, close=0)       "(("           "()"   (open=1, close=1)
                                   │              │     (only '(' allowed)
  Depth 3 (open=2, close=1)      "(()"          "()("
                                   │              │
  Depth 4 (Base: length == 4)    "(())"         "()()"


*/



import java.util.ArrayList;
import java.util.List;

// Invariant:
// 1. At every recursive call, `0 <= close <= open <= n` and `path.length() == open + close`.
// 2. Every prefix in `path` has at least as many '(' as ')', guaranteeing it can always be
//    completed into a well-formed parentheses string of length `2 * n`.
// 3. Branching `open < n` and `close < open` explores every valid Catalan configuration
//    exactly once with zero invalid leaves generated.
public class GenerateParentheses {

    public List<String> generateParenthesis(int n) {
        if (n <= 0) {
            return List.of();
        }

        List<String> result = new ArrayList<>();
        backtrack(n, 0, 0, new StringBuilder(2 * n), result);
        return result;
    }

    private void backtrack(int n, int open, int close, StringBuilder path, List<String> result) {
        // 1. Base case: placed all n opening and n closing parentheses
        if (path.length() == 2 * n) {
            result.add(path.toString());
            return;
        }

        // 2. Choice 1: place '(' if we haven't used all n opening parentheses
        if (open < n) {
            path.append('(');
            backtrack(n, open + 1, close, path, result);
            path.deleteCharAt(path.length() - 1);
        }

        // 3. Choice 2: place ')' only if an unmatched '(' exists
        if (close < open) {
            path.append(')');
            backtrack(n, open, close + 1, path, result);
            path.deleteCharAt(path.length() - 1);
        }
    }
}


/*

 Complexity Analysis (Catalan Number Bound)
 Time Complexity: $O\left(\frac{4^n}{\sqrt{n}}\right)$Because open < n and close < open prune all invalid prefixes upfront, the recursion tree generates only valid strings—whose exact count is the $n$-th Catalan number $C_n = \frac{1}{n+1}\binom{2n}{n} \sim \frac{4^n}{n\sqrt{\pi n}}$, multiplied by $O(n)$ to build path.toString() at each leaf.
 Auxiliary Space Complexity: $O(n)$Both the recursion stack depth and the StringBuilder buffer grow to at most $2n$ characters (excluding the output list).

*/