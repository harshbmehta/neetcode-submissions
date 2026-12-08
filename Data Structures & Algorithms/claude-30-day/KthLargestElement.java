import java.util.PriorityQueue;

public class KthLargestElement {
    static int findKthLargest(int[] nums, int k) {
        if(k < 1 || k > nums.length) return -1;
        PriorityQueue<Integer> pque = new PriorityQueue<>();

        for(int i: nums) {
            if(pque.size() < k) {
                pque.offer(i);
            } else if(pque.peek() < i) {
                pque.poll();
                pque.offer(i);
            }
        }
        return pque.poll();
    }
}

// TimeComplexity: O(n) for nums traversal, O(nlogk) for rebalancing and maintaining min heap of size k
// Space Complexity: O(k) k is number of element

