public class BSTLCARetry {
    class TreeNode {
      int val;
      TreeNode left;
      TreeNode right;
      TreeNode(int x) { val = x; }
  }

  public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
    if (root == null || p == null || q == null) {
        return null;
    }
    
    while(root.val != p.val && root.val != q.val) {
        if(root.val < p.val && root.val < q.val) {
            root = root.right;
        } else if(root.val > p.val && root.val > q.val) {
            root = root.left;
        } else {
            break;
        }
    }
    return root;
  }
}
