// Invariant:
// 1. At entry to `backtrack`, `current` holds a valid partial permutation of length `k`
//    (0 <= k <= nums.length), where every element in `current` is distinct.
// 2. `used[i] == true` if and only if `nums[i]` is currently present in `current`.
// 3. When `current.size() == nums.length`, `current` is a complete permutation and is
//    snapshotted into `res`. For every index `i` where `!used[i]`, we mark `used[i] = true`,
//    append `nums[i]`, recurse, and undo both mutations upon return.


public class Solution {

    public List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        if (nums == null || nums.length == 0) {
            return res;
        }

        boolean[] used = new boolean[nums.length];
        List<Integer> current = new ArrayList<>(nums.length);
        backtrack(nums, used, current, res);
        return res;
    }

    private void backtrack(
            int[] nums,
            boolean[] used,
            List<Integer> current,
            List<List<Integer>> res) {
        if (current.size() == nums.length) {
            res.add(new ArrayList<>(current));
            return;
        }

        for (int i = 0; i < nums.length; i++) {
            if (used[i]) {
                continue;
            }

            used[i] = true;
            current.add(nums[i]);

            backtrack(nums, used, current, res);

            current.remove(current.size() - 1);
            used[i] = false;
        }
    }
}