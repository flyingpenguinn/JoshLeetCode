// LC 2088 Count Fertile Pyramids in a Land. Redo 2026-12-13 (daily). Brute force: from each apex, extend row by row
// while the row span [j - d, j + d] is all 1s (row prefix sums, O(1) per row); a run of h rows gives h - 1 pyramids.
// Inverse pyramids = same scan going upward. Worst case m * n * min(m, n / 2) ~ 2.2e7 with m * n <= 1e5.
// O(mn) alternative: dp[i][j] = min(dp[i+1][j-1], dp[i+1][j], dp[i+1][j+1]) + 1 (same shape as 221 Maximal Square).
public class CountFertilePyramidsInLand {
    public int countPyramids(int[][] a) {
        int m = a.length;
        int n = a[0].length;
        int[][] pref = new int[m][n];
        for (int i = 0; i < m; ++i) {
            for (int j = 0; j < n; ++j) {
                pref[i][j] = (j == 0 ? 0 : pref[i][j - 1]) + a[i][j];
            }
        }
        int res1 = way(a, pref, 0, 1);
        int res2 = way(a, pref, m - 1, -1);
        return res1 + res2;
    }


    private int way(int[][] a, int[][] pref, int rowstart, int rowadd) {
        int m = a.length;
        int n = a[0].length;
        int res = 0;
        for (int i = rowstart; i < m && i >= 0; i += rowadd) {
            for (int j = 0; j < n; ++j) {
                if (a[i][j] == 1) {
                    int lastk = i;
                    for (int k = i + rowadd; k < m && k >= 0; k += rowadd) {
                        int diff = Math.abs(k - i);
                        int end = j + diff;
                        int start = j - diff;
                        if (start >= 0 && end < n) {
                            int ones = pref[k][end] - (start == 0 ? 0 : pref[k][start - 1]);
                            if (ones != 2 * diff + 1) {
                                break;
                            }
                        } else {
                            break;
                        }
                        lastk = k;
                    }
                    int rows = Math.abs(lastk - i) + 1;

                    res += rows - 1;
                }
            }
        }
        return res;
    }
}
