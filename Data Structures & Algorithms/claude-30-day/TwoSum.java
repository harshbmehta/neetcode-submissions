import java.util.*;

public class TwoSum {
    static int[] twoSum(int[] nums, int target) {
        int []res = new int[2];
        if(nums.length < 2) return res;

        Map<Integer, Integer> numMap = new HashMap<>();

        for (int i=0; i<nums.length;i++) {
            int num2 = target - nums[i];
            if(numMap.containsKey(num2)) {
                res[0] = i;
                res[1] = numMap.get(num2);
                return res; //since only one unique pair, no need to complete entire traversal
            } else {
                numMap.put(nums[i], i);
            }
        }
        return res;
    } 
}
