/*

There are n cities. Some are directly connected and some aren't, but connections can chain: if city a is connected to b, and b is connected to c, then a and c are connected indirectly.

A province is a group of cities that are directly or indirectly connected, with no connection to any city outside the group.

You get an n x n matrix isConnected, where isConnected[i][j] = 1 means cities i and j are directly connected, and 0 means they aren't. Return the total number of provinces.


Example 1
isConnected = [[1,1,0],
               [1,1,0],
               [0,0,1]]
Output: 2          provinces: {0,1} and {2}

Example 2
isConnected = [[1,0,0],
               [0,1,0],
               [0,0,1]]
Output: 3          every city is alone

Example 3
isConnected = [[1,1,1],
               [1,1,0],
               [1,0,1]]
Output: 1          0 links to 1 and 2, so all three are one province


// Invariant:
// 1. `parents` partitions {0 .. n-1} into disjoint trees; `find(x)` returns the
//    canonical root of `x`'s connected component while compressing paths along the way.
// 2. For every root `r`, `size[r]` equals the exact number of nodes in `r`'s component.
// 3. `components` equals the exact number of disjoint sets remaining, starting at `n`
//    and decrementing by 1 each time `union(i, j)` merges two previously distinct roots.
*/
public class NumberOfProvinces {
    public int findConnectedProvinces(int [][]roads) {
        UnionFind uf = new UnionFind(roads.length);

        for(int i=0; i<roads.length; i++) {
            for(int j=i+1; j<roads[0].length; j++) {
                if(roads[i][j] == 1) {
                    uf.union(i, j);
                }
            }
        }

        return uf.connComponents();
    }

    private static class UnionFind {
        int components;
        int []parents;
        int [] size;
        UnionFind(int n) {
            components = n;
            parents = new int[n];
            size = new int[n];
            for(int i=0; i<n; i++) {
                parents[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if(parents[x] != x) parents[x] = find(parents[x]);
            return parents[x];
        }

        boolean union(int x, int y) {
            int rx = find(x);
            int ry = find(y);

            if(rx == ry) return false;

            if(size[rx] < size[ry]) {
                parents[rx] = ry;
                size[ry] += size[rx];
            } else {
                parents[ry] = rx;
                size[rx] += size[ry];
            }

            components--;
            return true;
        }

        int connComponents() {
            return components;
        }
    }
}
