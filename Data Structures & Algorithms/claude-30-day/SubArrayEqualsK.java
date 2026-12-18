import java.util.HashMap;
import java.util.Map;

// Invariant:
// 1. `currentSum` holds the sum of `nums[0 .. i]`.
// 2. `prefixFreq` maps every prefix sum seen strictly before index `i` (including the empty
//    prefix 0) to the number of times it occurred.
// 3. Adding `prefixFreq.getOrDefault(currentSum - k, 0)` counts all valid subarrays ending at `i`.

public class SubArrayEqualsK {

    public int subarraySum(int[] nums, int k) {
        if (nums == null || nums.length == 0) {
            return 0;
        }

        // Pre-size map to avoid rehashing: worst-case (nums.length + 1) distinct prefix sums
        Map<Integer, Integer> prefixFreq = new HashMap<>((int) ((nums.length + 1) / 0.75f) + 1);
        prefixFreq.put(0, 1);

        int currentSum = 0;
        int count = 0;

        for (int num : nums) {
            currentSum += num;

            // 1. Lookup complement BEFORE recording currentSum (critical when k == 0)
            count += prefixFreq.getOrDefault(currentSum - k, 0);

            // 2. Record current prefix sum frequency
            prefixFreq.merge(currentSum, 1, Integer::sum);
        }

        return count;
    }
}



/*

Complexity Analysis

- Time Complexity: O(N) — single linear pass with O(1) average HashMap lookup and insertion per element.
- Auxiliary Space Complexity: O(N) — prefixFreq stores at most N + 1 distinct prefix sums in the worst case.

*/