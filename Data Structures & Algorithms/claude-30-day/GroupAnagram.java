import java.util.*;

public class GroupAnagram {
    static List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> stringMap = new HashMap<>();

        for(String s: strs) {
            int[] counts = new int[26];
            for (char c : s.toCharArray()) counts[c - 'a']++;

            StringBuilder sb = new StringBuilder();
            for (int c : counts) sb.append('#').append(c);   // e.g. "#1#0#0#0#1..." for "ae..."
            stringMap.computeIfAbsent(sb.toString(), x -> new ArrayList<>()).add(s);
        }

        return new ArrayList<>(stringMap.values());
    }

    public static void main(String [] s) {
        String[] str = new String[]{"eat","tea","tan","ate","nat","bat"};
        List<List<String>> res = groupAnagrams(str);

        res.forEach(System.out::println);
    }
}
