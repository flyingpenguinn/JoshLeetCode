import java.util.ArrayDeque;
import java.util.Deque;

// Weekly 531 Q2 (2026-12-05, zero AI). Multi-source BFS: every boundary cell with a side open to the outside starts at 1.
// Shared sides are consistent, so checking the current cell's bit is enough.
public class MinStepsToTargetWithOpenSides {
    private int[][] dirs = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    public int minStepsToTarget(int[][] grid, int[] target) {
        int m = grid.length;
        int n = grid[0].length;
        Deque<int[]> q = new ArrayDeque<>();
        boolean[][] v = new boolean[m][n];
        for (int i = 0; i < m; ++i) {
            for (int j = 0; j < n; ++j) {
                for (int di = 0; di < 4; ++di) {
                    if (i == 0 || i == m - 1 || j == 0 || j == n - 1) {
                        int ni = i + dirs[di][0];
                        int nj = j + dirs[di][1];
                        if (ni < 0 || ni >= m || nj < 0 || nj >= n) {
                            if ((((grid[i][j]) >> di) & 1) == 1) {
                                q.offerLast(new int[]{i, j, 1});
                                v[i][j] = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
        while (!q.isEmpty()) {
            int[] top = q.pollFirst();
            int r = top[0];
            int c = top[1];
            int cd = top[2];
            if (r == target[0] && c == target[1]) {
                return cd;
            }
            for (int di = 0; di < 4; ++di) {

                int nr = r + dirs[di][0];
                int nc = c + dirs[di][1];
                boolean open = (((grid[r][c]) >> di) & 1) == 1;
                if (nr >= 0 && nr < m && nc >= 0 && nc < n && open && !v[nr][nc]) {
                    q.offerLast(new int[]{nr, nc, cd + 1});
                    v[nr][nc] = true;
                }
            }
        }
        return -1;
    }
}
