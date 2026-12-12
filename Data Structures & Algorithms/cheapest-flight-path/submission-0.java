class Solution {
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        if(src == dst) return 0;

        List<int[]>[] adjArr = new ArrayList[n];
        for(int i=0; i<n;i++) {
            adjArr[i] = new ArrayList();
        }

        for(int[] flight: flights) {
            adjArr[flight[0]].add(new int[]{flight[1], flight[2]});
        }

        int [] price = new int[n];
        Arrays.fill(price, Integer.MAX_VALUE);
        price[src] = 0;
        
        ArrayDeque<int[]> queue = new ArrayDeque();
        queue.offer(new int[]{0, src, 0});

        while(!queue.isEmpty()) {
            int[] curr = queue.poll();
            int cost = curr[0];
            int loc = curr[1];
            int stops = curr[2];

            if(stops > k) continue;

            for(int[] adjList: adjArr[loc]) {
                int nei = adjList[0], w = adjList[1];
                int nextCost = cost + w;
                if(nextCost < price[nei]) {
                    price[nei] = nextCost;
                    queue.offer(new int[] {
                        nextCost, nei, stops+1
                    });
                }
            }

            

        }
        return price[dst] == Integer.MAX_VALUE ? -1 : price[dst];




    }
}
