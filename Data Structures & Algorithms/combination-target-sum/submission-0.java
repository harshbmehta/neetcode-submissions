class Solution {
    public List<List<Integer>> combinationSum(int[] nums, int target) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> numList = new ArrayList<>();

        backtracking(res, numList, 0, nums, target);

        return res;
    }

    private void backtracking(List<List<Integer>> res, List<Integer> numList, int i, int[] nums, int target) {
        if(target == 0) {
            res.add(new ArrayList(numList));
            return;
        }
        if(target < 0 || i>=nums.length) {
            return;
        }

        numList.add(nums[i]);
        backtracking(res, numList, i, nums, target-nums[i]);
        numList.remove(numList.size() - 1);
        backtracking(res, numList, i+1, nums, target);
    }
}
