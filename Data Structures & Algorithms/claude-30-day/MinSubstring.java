import java.util.*;

public class MinSubstring {
    public String minWindow(String s, String t) {
        Map<Character, Integer> countT = new HashMap();
        Map<Character, Integer> window = new HashMap<>();

        for(char c: t.toCharArray()) {
            countT.put(c, countT.getOrDefault(c, 0)+1);
        }

        int have=0;
        int need = countT.size();

        int l = 0;
        int resLen = Integer.MAX_VALUE;
        int[] resIdx = new int[] {0,0};

        for(int r=0;r<s.length();r++) {
            char schar = s.charAt(r);
            window.put(schar, window.getOrDefault(schar, 0)+1);

            if(countT.containsKey(schar) && window.get(schar).equals(countT.get(schar))) {
                have++;
            }

            while(have == need) {
                if(r-l+1<resLen) {
                    resLen = r-l+1;
                    resIdx[0] = l;
                    resIdx[1] = r;
                }

                char leftChar = s.charAt(l); 
               window.put(leftChar, window.get(leftChar) - 1); 
               if(countT.containsKey(leftChar) && window.get(leftChar) < countT.get(leftChar)) {
                have--; 
               }

               l++;
            }
        }
        return resLen == Integer.MAX_VALUE ? "" : s.substring(resIdx[0], resIdx[1] + 1);
    }
}
