import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class DijkstraAlgo {
    public int networkDelayTime(int[][] times, int n, int k) {
        Map<Integer, List<int[]>> edges = new HashMap<>();
        
        for (int[] time : times) {
            edges.computeIfAbsent(time[0], item -> new ArrayList<>()).add(new int[] { time[1], time[2] });
        }

        Set<Integer> visited = new HashSet<>();
        PriorityQueue<int[]> pque = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pque.offer(new int[] { 0, k });

        while (!pque.isEmpty()) {
            int[] curr = pque.poll();
            int w1 = curr[0];
            int n1 = curr[1];

            if (visited.contains(n1)) {
                continue;
            }
            visited.add(n1);
            for (int[] edge : edges.get(n1)) {
                int w2 = edge[1];
                int n2 = edge[0];
                if (!visited.contains(n2)) {
                    pque.offer(new int[] { w1 + w2, n2 });
                }
            }
        }

        if (visited.size() != n) {
            return -1;
        }
        return pque.peek()[0];
    }
}
