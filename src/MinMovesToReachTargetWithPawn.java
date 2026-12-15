import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// LC 4143 Minimum Moves to Reach Target With a Pawn (2026-12-15). BFS over (row, col, piece): pawn -> at row 8
// promote to knight or queen (rook / bishop moves are subsets of the queen's). Knight is kept: its moves are not a
// subset of the queen's. First version allowed row/col 0 (off board); it still passed because the queen reaches any
// square in <= 2 moves and an off-board knight detour needs >= 2, but the bound is fixed to 1..8.
public class MinMovesToReachTargetWithPawn {
    private int[][] hdirs = {{-2, 1}, {2, 1}, {-2, -1}, {2, -1}, {-1, 2}, {1, 2}, {-1, -2}, {1, -2}};
    private int[][] qdirs = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public int minMoves(int[] start, int[] target) {
        int n = 8;
        // r, c, state, dist
        // state 1, 2: knight or queen
        Deque<int[]> q = new ArrayDeque<>();
        boolean[][][] seen = new boolean[n + 1][n + 1][5];
        q.offerLast(new int[]{start[0], start[1], 0, 0});
        seen[start[0]][start[1]][0] = true;
        while (!q.isEmpty()) {
            int[] top = q.pollFirst();
            int r = top[0];
            int c = top[1];
            int cst = top[2];
            int cd = top[3];

            if (r == target[0] && c == target[1]) {
                return cd;
            }
            int nd = cd + 1;
            List<int[]> cand = new ArrayList<>();
            if (cst == 0) {
                if (r == 2) {
                    cand.add(new int[]{r + 1, c, cst, nd});
                    cand.add(new int[]{r + 2, c, cst, nd});
                } else if (r + 1 < n) {
                    cand.add(new int[]{r + 1, c, cst, nd});
                } else if (r + 1 == n) {
                    cand.add(new int[]{r + 1, c, 1, nd});
                    cand.add(new int[]{r + 1, c, 2, nd});
                } else {
                    // r == n to start with: promote for free
                    cand.add(new int[]{r, c, 1, cd});
                    cand.add(new int[]{r, c, 2, cd});
                }
            } else if (cst == 1) {
                for (int[] hd : hdirs) {
                    int nr = r + hd[0];
                    int nc = c + hd[1];
                    cand.add(new int[]{nr, nc, 1, nd});
                }
            } else {
                for (int[] rd : qdirs) {
                    int rx = rd[0];
                    int cx = rd[1];
                    for (int len = 1; len <= n; ++len) {
                        int nr = r + rx * len;
                        int nc = c + cx * len;
                        cand.add(new int[]{nr, nc, 2, nd});
                    }
                }
            }
            for (int[] candi : cand) {
                int nr = candi[0];
                int nc = candi[1];
                int nst = candi[2];
                if (nr >= 1 && nr <= n && nc >= 1 && nc <= n && !seen[nr][nc][nst]) {
                    seen[nr][nc][nst] = true;
                    q.offerLast(candi);
                }
            }
        }
        return -1;
    }

}
