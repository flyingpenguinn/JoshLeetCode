// LC 2088 Count Fertile Pyramids in a Land. Redo 2026-12-13 (daily). Brute force: from each apex, extend row by row
// while the row span [j - d, j + d] is all 1s (row prefix sums, O(1) per row); a run of h rows gives h - 1 pyramids.
// Inverse pyramids = same scan going upward. Worst case m * n * min(m, n / 2) ~ 2.2e7 with m * n <= 1e5.
// O(mn) version: CountFertilePyramidsInLandDp below (same "three shifted copies, min + 1" shape as 221 Maximal Square).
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

// O(mn) rewrite (2026-12-13, Josh). dp[i][j] = tallest pyramid with apex (i, j) = min of the three cells below + 1.
// The inverse pass reuses dp without clearing: a 1-cell in row i - 1 is always rewritten before row i reads it,
// and 0-cells stay 0 from the first pass.
class CountFertilePyramidsInLandDp {
    public int countPyramids(int[][] a) {
        int m = a.length;
        int n = a[0].length;
        int[][] dp = new int[m][n];
        int res = 0;
        for (int i = m - 1; i >= 0; --i) {
            for (int j = 0; j < n; ++j) {
                if (a[i][j] == 1) {
                    int v1 = i == m - 1 ? 0 : dp[i + 1][j];
                    int v2 = (i == m - 1 || j == n - 1) ? 0 : dp[i + 1][j + 1];
                    int v3 = (i == m - 1 || j == 0) ? 0 : dp[i + 1][j - 1];
                    dp[i][j] = Math.min(v1, Math.min(v2, v3)) + 1;
                    int cur = dp[i][j] - 1;
                    res += cur;
                }
            }
        }

        for (int i = 0; i < m; ++i) {
            for (int j = 0; j < n; ++j) {
                if (a[i][j] == 1) {
                    int v1 = (i == 0 ? 0 : dp[i - 1][j]);
                    int v2 = (i == 0 || j == n - 1) ? 0 : dp[i - 1][j + 1];
                    int v3 = (i == 0 || j == 0) ? 0 : dp[i - 1][j - 1];
                    dp[i][j] = Math.min(v1, Math.min(v2, v3)) + 1;
                    int cur = dp[i][j] - 1;
                    res += cur;
                }
            }
        }
        return res;
    }
}
