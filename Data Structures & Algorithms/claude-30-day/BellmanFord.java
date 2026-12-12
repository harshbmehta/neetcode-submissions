import java.util.Arrays;

public class BellmanFord {

    private static final int INF = Integer.MAX_VALUE;

    public static int[] shortestPaths(int n, int[][] edges, int src) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;

        // 1. Relax all edges up to (n - 1) passes
        for (int pass = 1; pass <= n - 1; pass++) {
            boolean updated = false;

            for (int[] edge : edges) {
                int u = edge[0], v = edge[1], w = edge[2];
                if (dist[u] != INF && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    updated = true;
                }
            }

            // Early exit: if no distance improved in an entire pass, we are already done!
            if (!updated) {
                break;
            }
        }

        // 2. One extra pass: if any edge still relaxes, a reachable negative cycle exists
        for (int[] edge : edges) {
            int u = edge[0], v = edge[1], w = edge[2];
            if (dist[u] != INF && dist[u] + w < dist[v]) {
                throw new IllegalStateException("Graph contains a negative-weight cycle");
            }
        }

        return dist;
    }

    public static void main(String[] args) {
        int n = 5;
        int[][] edges = {
            {0, 1, 5}, // 0 -> 1 (weight 5)
            {0, 2, 4}, // 0 -> 2 (weight 4)
            {1, 3, 3}, // 1 -> 3 (weight 3)
            {2, 1, 6}, // 2 -> 1 (weight 6)
            {3, 2, 2}  // 3 -> 2 (weight 2)
        };

        int[] dist = shortestPaths(n, edges, 0);
        for (int v = 0; v < n; v++) {
            System.out.println("Node " + v + " -> " + (dist[v] == INF ? "INF" : dist[v]));
        }
    }
}