// Invariant:
// 1. At the end of every outer loop step, the inclusive window [left, right]
//    contains only unique characters.
// 2. `charSet` holds the exact characters inside charArr[left..right] — no more, no less.
// 3. The two always agree because whenever charArr[right] is already in `charSet`,
//    we remove charArr[left] from `charSet` and advance `left++` until charArr[right]
//    is evicted, before adding charArr[right] and measuring (right - left + 1).



public class Solution {
    public int lengthOfLongestSubstring(String s) {
        if (s == null || s.isEmpty()) {
            return 0;
        }

        Set<Character> charSet = new HashSet<>();
        // char[] chars = s.toCharArray();
        int left = 0;
        int maxLen = 0;

        // for (int right = 0; right < chars.length; right++) {
        //     char current = chars[right];

        //     // Shrink from the left until `current` is no longer in the window
        //     while (charSet.contains(current)) {
        //         charSet.remove(chars[left]);
        //         left++;
        //     }

        //     charSet.add(current);
        //     maxLen = Math.max(maxLen, right - left + 1);
        // }

        for(int right = 0; right<s.length(); right++) {
            char current = s.charAt(right);

            while(charSet.contains(current)) {
                charSet.remove(s.charAt(left));
                left++;
            }

            charSet.add(current);
            maxLen = Math.max(maxLen, right-left+1);
        }

        return maxLen;
    }
}

// Time Complexity: O(n) — each character is added to `charSet` once by `right` and removed at most once by `left` (at most 2n operations).
// Space Complexity: O(min(n, Σ)) — `charSet` stores at most the character set size Σ (e.g., 128 for ASCII), which is O(1) bounded space.