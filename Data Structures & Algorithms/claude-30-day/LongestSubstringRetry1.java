/*

Problem: Longest Substring Without Repeating Characters. Given a string s, find the length of the longest contiguous substring without duplicate characters. 
Examples:Input: s = "abcabcbb" $\rightarrow$ Output: 3 (The longest substring is "abc", with length 3.)Input: s = "bbbbb" $\rightarrow$ Output: 1 (The longest substring is "b", with length 1.)Input: s = "pwwkew" $\rightarrow$ Output: 3 (The longest substring is "wke", with length 3. Notice "pwke" is a subsequence, not a contiguous substring.)Constraints:$0 \le \text{s.length} \le 5 \times 10^4$s consists of English letters, digits, symbols, and spaces.
*/

import java.util.HashSet;
import java.util.Set;

public class LongestSubstringRetry1 {

    public String findLongestSubstring(String s) {
            Set<Character> charSet = new HashSet<>();
            char[] charArr = s.toCharArray();
            int left=0;
            int right=0;
            int len = 0;

            while(right<s.length()) {
                if(charSet.contains(charArr[right])) {
                    len = Math.max(len, right - left);
                    while(charSet.contains(charArr[left])) {
                        charSet.remove(charArr[left]);
                        left++;
                    }
                } 
                charSet.add(charArr[right]);
                right++;
            }
            return 

    }


    
}
