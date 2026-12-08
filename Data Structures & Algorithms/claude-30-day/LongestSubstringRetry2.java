/*
Given a string s, find the length of the longest substring without duplicate characters.

A substring is a contiguous sequence of characters within a string.


Example 1:

Input: s = "zxyzxyz"

Output: 3
Explanation: The string "xyz" is the longest without duplicate characters.


Example 2:

Input: s = "xxxx"

Output: 1

Constraints:

0 <= s.length <= 50,000
s may consist of printable ASCII characters.
 */

import java.util.HashSet;
import java.util.Set;

public class LongestSubstringRetry2 {
    public int findLongestSubstring(String s) {
        if(s == null || s.length() == 0) return 0;

        Set<Character> charSet = new HashSet<>();
        int maxLen = 0;
        int left = 0;
        
        for(int right = 0; right<s.length(); right++) {
            char current = s.charAt(right);

            while(charSet.contains(current)) {
                maxLen = Math.max(maxLen, right-left);
                charSet.remove(s.charAt(left));
                left++;
            }

            charSet.add(current);
        }

        return maxLen;
    }
}
