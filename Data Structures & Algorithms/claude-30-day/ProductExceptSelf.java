public class ProductExceptSelf {
    public int[] productExceptSelf(int[] nums) {
        int left = 1;
        int[] res = new int[nums.length];

        res[0] = 1;
        for(int i=1;i<nums.length;i++) {
            left = left * res[i-1];
            res[i] = left;
        }

        int right = 1;
        for(int i=nums.length-2; i>=0;i--) {
            right = right * nums[i+1];
            res[i] = res[i] * right;
        }
        return res;
    }
}
