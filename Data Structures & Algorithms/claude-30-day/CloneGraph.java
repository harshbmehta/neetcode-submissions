/*
Definition for a Node.
class Node {
    public int val;
    public List<Node> neighbors;
    public Node() {
        val = 0;
        neighbors = new ArrayList<Node>();
    }
    public Node(int _val) {
        val = _val;
        neighbors = new ArrayList<Node>();
    }
    public Node(int _val, ArrayList<Node> _neighbors) {
        val = _val;
        neighbors = _neighbors;
    }
}
*/

import java.util.*;

public class CloneGraph {
    public Node cloneGraph(Node node) {
        if(node == null) return node;

        Deque<Node> queue = new ArrayDeque<>();
        queue.offer(node);
        Map<Node, Node> oldToNew = new HashMap<>();
        oldToNew.put(node, new Node(node.val, new ArrayList<>(node.neighbors)));

        while(!queue.isEmpty()) {
            Node curr = queue.poll();

            for(Node neighbor: curr.neighbors) {
                if(!oldToNew.containsKey(neighbor)) {
                    oldToNew.put(neighbor, new Node(neighbor.val, new ArrayList<>(neighbor.neighbors)));
                    queue.offer(neighbor);
                }
            }
        }
        return node;
    }

    class Node {
        public int val;
        public List<Node> neighbors;
        public Node() {
            val = 0;
            neighbors = new ArrayList<Node>();
        }
        public Node(int _val) {
            val = _val;
            neighbors = new ArrayList<Node>();
        }
        public Node(int _val, ArrayList<Node> _neighbors) {
            val = _val;
            neighbors = _neighbors;
        }
}
}