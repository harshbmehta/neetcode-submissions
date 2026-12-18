import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class DijkstraRaw {

    private static final int INF = Integer.MAX_VALUE;

    public static int[] shortestPaths(int n, int[][] edges, int src) {
        // 1. Build adjacency list (unlike Bellman-Ford, Dijkstra needs outgoing neighbors per node)
        List<List<int[]>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            adj.get(edge[0]).add(new int[]{edge[1], edge[2]}); // {to, weight}
        }

        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;

        boolean[] finalized = new boolean[n];

        // Min-heap stores {distance, node}, ordered by smallest distance first
        PriorityQueue<int[]> minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        minHeap.offer(new int[]{0, src});

        while (!minHeap.isEmpty()) {
            int[] curr = minHeap.poll();
            int d = curr[0], u = curr[1];

            // Skip stale heap entries for vertices already finalized
            if (finalized[u]) {
                continue;
            }
            finalized[u] = true;

            // Relax only outgoing edges from the newly finalized vertex `u`
            for (int[] neighbor : adj.get(u)) {
                int v = neighbor[0], w = neighbor[1];
                if (!finalized[v] && d + w < dist[v]) {
                    dist[v] = d + w;
                    minHeap.offer(new int[]{dist[v], v});
                }
            }
        }

        return dist;
    }

    public static void main(String[] args) {
        int n = 5;
        int[][] edges = {
            {0, 1, 5},
            {0, 2, 4},
            {1, 3, 3},
            {2, 1, 6},
            {3, 2, 2}
        };

        int[] dist = shortestPaths(n, edges, 0);
        for (int v = 0; v < n; v++) {
            System.out.println("Node " + v + " -> " + (dist[v] == INF ? "INF" : dist[v]));
        }
    }
}