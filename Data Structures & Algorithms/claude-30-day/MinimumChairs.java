import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class MinimumChairs {

public int minChairsWithHeap(int[] S, int[] E) {
    int n = S.length;
    int[][] guests = new int[n][2];
    for (int i = 0; i < n; i++) {
        guests[i][0] = S[i];
        guests[i][1] = E[i];
    }

    // Sort by arrival time ascending
    Arrays.sort(guests, Comparator.comparingInt(a -> a[0]));

    // Min-heap stores departure times of currently occupied chairs
    PriorityQueue<Integer> activeDepartures = new PriorityQueue<>();
    int maxChairs = 0;

    for (int[] guest : guests) {
        int arrival = guest[0];
        int departure = guest[1];

        // Reuse a chair if the earliest departing guest leaves at or before arrival
        if (!activeDepartures.isEmpty() && activeDepartures.peek() <= arrival) {
            activeDepartures.poll();
        }
        activeDepartures.offer(departure);
        maxChairs = Math.max(maxChairs, activeDepartures.size());
    }
    return maxChairs;
}
}