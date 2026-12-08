import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class LevelOrderTraversal {
    class TreeNode {
      int val;
      TreeNode left;
      TreeNode right;
      TreeNode(int x) { val = x; }
  }

  public List<List<Integer>> levelOrder(TreeNode root) {
            List<List<Integer>> res = new ArrayList<>();
            if(root == null) return res;

            Deque<TreeNode> que = new ArrayDeque<>();
            que.offer(root);

            while(!que.isEmpty()) {
                int len = que.size();
                List<Integer> levellist = new ArrayList<>();

                for(int i=0; i<len; i++) {
                    TreeNode curr = que.poll();
                    levellist.add(curr.val);
                    if(curr.left != null) {
                        que.offer(curr.left);
                    }
                    if(curr.right !=null) {
                        que.offer(curr.right);
                    }
                }
                res.add(levellist);
            }
            return res;
    }

}
