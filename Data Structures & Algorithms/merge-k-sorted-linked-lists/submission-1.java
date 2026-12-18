/**
 * Definition for singly-linked list.
 * public class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode() {}
 *     ListNode(int val) { this.val = val; }
 *     ListNode(int val, ListNode next) { this.val = val; this.next = next; }
 * }
 */

class Solution {
    public ListNode mergeKLists(ListNode[] lists) {
        
        PriorityQueue<ListNode> pque = new PriorityQueue<>(Comparator.comparingInt(a -> a.val));

        for (ListNode list : lists) {
            if (list != null) {
                pque.offer(list);
            }
        }
        
        ListNode dummy = new ListNode(0);
        ListNode res = dummy;

        while(!pque.isEmpty()) {
            ListNode minNode = pque.poll();
            dummy.next = minNode;
            dummy=dummy.next;

            if(minNode.next!=null) {
                pque.offer(minNode.next);
            }
            
        }

        return res.next;
        
    }
}
