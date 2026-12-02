import java.util.ArrayDeque;
import java.util.Deque;

public class RottingOranges {
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public int orangesRotting(int[][] grid) { 
        Deque<int[]> que = new ArrayDeque<>();
        int freshCount = 0;
        int minutes=0;

        for(int i=0; i<grid.length;i++) {
            for(int j=0;j<grid[0].length;j++) {
                if(grid[i][j] == 2) {
                    que.offer(new int[] {i, j});
                } else if(grid[i][j] == 1) {
                    freshCount++;
                }
            }
        }

        if(freshCount == 0) return minutes; //no fresh oranges
        

        while (!que.isEmpty() && freshCount > 0) {
            int levelSize = que.size();
            minutes++;

            for (int i = 0; i < levelSize; i++) {
                int[] curr = que.poll();
                for (int[] dir : DIRS) {
                    int nr = curr[0] + dir[0];
                    int nc = curr[1] + dir[1];

                    if (nr >= 0 && nr < grid.length && nc >= 0 && nc < grid[0].length && grid[nr][nc] == 1) {
                        grid[nr][nc] = 2; // Mark visited immediately to prevent duplicate enqueues
                        freshCount--;
                        que.offer(new int[]{nr, nc});
                    }
                }
            }
        }

        return freshCount == 0? minutes: -1;
    }
}
