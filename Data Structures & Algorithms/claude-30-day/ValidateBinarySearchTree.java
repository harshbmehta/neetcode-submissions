// Invariant:
// Binary Search tree is considered valid when left child is less than or equal to root
// and right child is strictly greater than root
// I am planning on approaching this problem using DFS where I will make sure
// the left child <= root < right child

public class ValidateBinarySearchTree {
    
    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;
        TreeNode(int val) { this.val = val; }
    }

    public boolean isValid(TreeNode root) {
        return dfs(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean dfs(TreeNode root, Long min, Long max) {
        if(root == null) return true;

        if(!(root.val < min && root.val > max)) {
            return false;
        } 

        return dfs(root.left, min, Long.valueOf(root.val)) && dfs(root.right, Long.valueOf(root.val), max);
    }
}

// timeComplexity: O(n) where height = n when the tree is skewed on any one side
// SpaceComplexity: Stack Size equal to O(N) when the tree is skewed on any one side
