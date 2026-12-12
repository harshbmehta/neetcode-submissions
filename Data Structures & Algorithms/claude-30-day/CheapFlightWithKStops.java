import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

// Invariant:
// 1. `q` processes states `(cost, node, stops)` in non-decreasing order of `stops` (0 .. k + 1).
// 2. `prices[v]` stores the minimum cost found so far to reach `v` using at most the
//    current wave's hop count (`stops + 1 <= k + 1`).
// 3. A state is enqueued only when `nextCost < prices[nei]`, pruning paths that are both
//    more expensive and take more stops than an already-discovered route.
public class CheapFlightWithKStops {

    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        if (src == dst) {
            return 0;
        }

        int[] prices = new int[n];
        Arrays.fill(prices, Integer.MAX_VALUE);
        prices[src] = 0;

        @SuppressWarnings("unchecked")
        List<int[]>[] adj = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            adj[i] = new ArrayList<>();
        }
        for (int[] flight : flights) {
            adj[flight[0]].add(new int[]{flight[1], flight[2]});
        }

        // ArrayDeque avoids LinkedList node object allocations on every offer/poll
        Queue<int[]> q = new ArrayDeque<>();
        q.offer(new int[]{0, src, 0});

        while (!q.isEmpty()) {
            int[] curr = q.poll();
            int cst = curr[0], node = curr[1], stops = curr[2];
            if (stops > k) {
                continue;
            }

            for (int[] neighbor : adj[node]) {
                int nei = neighbor[0], w = neighbor[1];
                int nextCost = cst + w;
                if (nextCost < prices[nei]) {
                    prices[nei] = nextCost;
                    q.offer(new int[]{nextCost, nei, stops + 1});
                }
            }
        }

        return prices[dst] == Integer.MAX_VALUE ? -1 : prices[dst];
    }
}