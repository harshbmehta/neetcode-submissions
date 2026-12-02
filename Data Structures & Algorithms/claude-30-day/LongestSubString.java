import java.util.*;

//TODO
public class LongestSubString {
    static int lengthOfLongestSubstring(String s) {
        int res = 0;
        int idx = 0;
        Set<Character> charSet = new HashSet();
        int j=1;
        char[] sArr = s.toCharArray();
        charSet.add(sArr[0]);
        while(j < s.length()) {
            if(!charSet.add(sArr[j])){
                res = Math.max(res, j-idx);
                while(sArr[idx] != sArr[j]) {
                    charSet.remove(sArr[idx]);
                    idx++;
                }}
                j++;
        }
        return res;
    }
}
