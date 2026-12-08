public class SimpleUnionFind {
    int [] parents;
    int [] size;
    int components;

    SimpleUnionFind(int n) {
        this.components = n;
        parents = new int[n];
        size = new int[n];

        for(int i=0; i<n; i++) {
            parents[i] = i;
            size[i] = 1;
        }
    }

    public int find(int x) {
        if(parents[x] != x) parents[x] = find(parents[x]);

        return parents[x];
    }

    public boolean union(int x, int y) {
        int rx = find(x);
        int ry = find(y);
        if(rx == ry) return false; // same parent, connected components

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
        
    boolean connected(int a, int b) { return find(a) == find(b); }
    int count()                     { return components; }
    int groupSize(int x)            { return size[find(x)]; }
}
