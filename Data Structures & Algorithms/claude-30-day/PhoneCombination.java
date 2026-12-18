import java.util.ArrayList;
import java.util.List;

/*
// Invariant:
// 1. `path` holds a valid partial letter prefix of length `index` matching `digits[0 .. index - 1]`.
// 2. At depth `index`, the loop branches over every letter mapped to `digits[index]`, appends it,
//    recurses to `index + 1`, and deletes the last character upon return so sibling branches
//    inherit the exact same prefix of length `index`.
//  */

public class PhoneCombination {
    private static final String[] KEYPAD = {
        "",     // 0
        "",     // 1
        "abc",  // 2
        "def",  // 3
        "ghi",  // 4
        "jkl",  // 5
        "mno",  // 6
        "pqrs", // 7
        "tuv",  // 8
        "wxyz"  // 9
    };

    List<String> res = new ArrayList<>();

public List<String> letterCombinations(String digits) {
        if (digits == null || digits.isEmpty()) {
            return List.of(); // Edge case: empty input must return [], not [""]
        }

        List<String> result = new ArrayList<>();
        backtrack(digits, 0, new StringBuilder(digits.length()), result);
        return result;
    }

    private void backtrack(String digits, int index, StringBuilder path, List<String> result) {
        // 1. Base case: one letter chosen for every digit
        if (index == digits.length()) {
            result.add(path.toString());
            return;
        }

        // 2. Explore candidate letters for the current digit
        String letters = KEYPAD[digits.charAt(index) - '0'];
        for (int i = 0; i < letters.length(); i++) {
            // 3. Make choice
            path.append(letters.charAt(i));

            // 4. Recurse to next digit position
            backtrack(digits, index + 1, path, result);

            // 5. Undo choice (backtrack)
            path.deleteCharAt(path.length() - 1);
        }
    }
}


/*

Empty Input Guard (digits.isEmpty()): Returning List.of() upfront is mandatory—without it, the base case index == 0 == digits.length() would run immediately and return [""] instead of [].
Time Complexity: $O(N \cdot 4^N)$, where $N = \text{digits.length()}$. Each digit maps to at most 4 letters ('7' and '9'), producing up to $4^N$ leaf combinations, and path.toString() copies $N$ characters at each leaf.   
Auxiliary Space Complexity: $O(N)$ for the recursion call stack and StringBuilder buffer (excluding the $O(N \cdot 4^N)$ output list). 


*/
