class Solution {
    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> subsets = new ArrayList<>();

        dfs(res, 0, nums, subsets);

        return res;
    }

    private void dfs(List<List<Integer>> res, int i, int[] nums, List<Integer> subsets) {
        if(i>=nums.length) {
            res.add(new ArrayList<>(subsets));
            return;
        }

        subsets.add(nums[i]);
        dfs(res, i+1, nums, subsets);
        subsets.remove(subsets.size() - 1);
        dfs(res,i+1, nums, subsets);
    }
}
