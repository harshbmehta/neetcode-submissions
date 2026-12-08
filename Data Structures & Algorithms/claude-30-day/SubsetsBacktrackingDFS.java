import java.util.*;

// Invariant:
// At the entry of `dfs(nums, i, subset, res)`, `subset` holds the exact sequence of
// elements chosen from the prefix `nums[0 .. i-1]`.
// - The left branch includes `nums[i]` and explores `nums[i+1 .. n-1]`.
// - `subset.remove(subset.size() - 1)` restores `subset` to its entry state before
//   the right branch excludes `nums[i]` and explores `nums[i+1 .. n-1]`.

public class SubsetsBacktrackingDFS {
    public List<List<Integer>> findSubsets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> subset = new ArrayList<>();

        dfs(res, subset, 0, nums);

        return res;
    }

    private void dfs(List<List<Integer>> res, List<Integer> subset, int i, int[] nums) {
        if(i>=nums.length) {
            res.add(new ArrayList<>(subset));
            return;
        }

        subset.add(nums[i]);
        dfs(res, subset, i+1, nums);
        subset.remove(subset.size() - 1);
        dfs(res, subset, i+1, nums);
    }
}
