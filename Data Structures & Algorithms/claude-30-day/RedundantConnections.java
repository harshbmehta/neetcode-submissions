public class RedundantConnections {
    public int[] findRedundantConnection(int[][] edges) {
        UnionFind uf = new UnionFind(edges.length+1);

        for(int [] edge: edges) {
            if(!uf.union(edge[0], edge[1])) {
                return edge;
            }
        }

        return new int[0];
    }

    private class UnionFind {
        private int[] parents;
        private int[] size;
        private int components;

        UnionFind(int n) {
            parents = new int[n];
            size = new int[n];
            components = n;
            for(int i=0;i<n;i++) {
                parents[i] = i;
                size[i] = 1;
            }
        }

        private int find(int x) {
            if(parents[x] != x) parents[x] = find(parents[x]);

            return parents[x];
        }

        private boolean union(int x, int y) {
            int rx = find(x);
            int ry = find(y);

            if(rx == ry) return false;

            if(size[rx] > size[ry]) {
                parents[ry] = rx; 
                size[rx] += size[ry];
            } else {
                parents[rx] = ry; 
                size[ry] += size[rx];
            }

            components--;
            return true;
        }   
    }
}
