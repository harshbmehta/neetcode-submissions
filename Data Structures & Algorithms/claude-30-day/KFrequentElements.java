import java.util.HashMap;
import java.util.*;

public class KFrequentElements {
    static int[] topKFrequent(int[] nums, int k) {
        Map<Integer, int[]> freqMap = new HashMap<>();

        for(int i=0; i<nums.length;i++) {
            if(freqMap.containsKey(nums[i])) {
                freqMap.get(nums[i])[0]++;
            } else {
                freqMap.put(nums[i], new int[]{1, nums[i]});
            }
        }

        PriorityQueue<int[]> minHeap = new PriorityQueue<>((x,y) -> Integer.compare(x[0], y[0]));

        for(int[] entry: freqMap.values()) {
            if(minHeap.size() < k) {
                minHeap.offer(entry);
            } else if(entry[0] > minHeap.peek()[0]) {
                minHeap.poll();
                minHeap.offer(entry);
            }
        }

        int[] res = new int[k];
        for(int i=0;i<k;i++) {
            res[i] = minHeap.poll()[1];
        }
        return res;
    }
}
