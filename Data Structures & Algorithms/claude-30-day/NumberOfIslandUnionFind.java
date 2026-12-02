public class NumberOfIslandUnionFind {

    int findConnectedIslands(int [][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;

       UnionFind uf = new UnionFind(rows * cols);

       int [][] directions = {{1,0}, {-1,0}, {0,1}, {0,-1}};

       int count=0;

       for(int i=0;i<rows;i++) {
        for(int j=0; j<cols; j++) {
            if(grid[i][j] == 1) {
                count++;
                for(int [] d: directions) {
                    int nr = i+d[0];
                    int nc = j+d[1];
                    if(nr >= 0 && nc >= 0 && nr < rows && nc < cols && grid[nr][nc]== 1) {
                        if(uf.union(i*cols+j, nr*cols+nc)) count--;
                    }
                }
            }
        }
       }

       return count;

    }

    class UnionFind {
        int components;
        int parent[];
        int size[];

        UnionFind(int x) {
            components = x;
            parent = new int[x];
            size = new int[x];
            for(int i=0; i<x; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if(parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        boolean union(int x, int y) {
            int rx = find(x);
            int ry = find(y);

            if(rx == ry) return false;

            if(size[rx] > size[ry]) {
                parent[ry] = rx;
                size[rx] = size[rx] + size[ry];
            } else {
                parent[rx] = ry;
                size[ry] = size[ry] + size[rx];
            }

            components--;
            return true;
        }

        int count() {
            return components;
        } 

    }
    
}
