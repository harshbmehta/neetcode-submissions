import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/*
// Invariant:
// 1. `intervals` is sorted by `start` ascending.
// 2. `minHeap` holds the `end` times of all currently active rooms, with the earliest-freeing
//    room at `minHeap.peek()`.
// 3. Because every `poll()` is paired with an `offer()`, `minHeap.size()` never shrinks and
//    equals the peak concurrent room count upon completion.


*/
public class MeetingRoom2 {
    public int minMeetingRooms(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return 0;
        }

        Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]));

        PriorityQueue<Integer> minHeap = new PriorityQueue<>(intervals.length);
        for (int[] meeting : intervals) {
            if (!minHeap.isEmpty() && minHeap.peek() <= meeting[0]) {
                minHeap.poll(); // Earliest-ending meeting finished; reuse its room
            }
            minHeap.offer(meeting[1]);
        }

        return minHeap.size();
    }
}
