// Daily 2026-12-08: 3892 variant (circular, +1 or -1 per operation, n <= 100), at least k peaks.
//
// TODO(Josh): coach reference, NOT my solution. Way out of our league for now (harder than a usual Q4).
//   Optional Q4+: rewrite it myself from scratch when I'm fresh. Notes: families/dp/dp-on-value.md
//   ("piecewise-linear cost -> candidates at breakpoints").
//
// 1. Peaks only go up, non-peaks (valleys) only go down. A valley ends at min(a[t], lowest adjacent peak - 1).
// 2. Raising a peak to h costs (h - a[p]) + sum over neighbors max(0, a[j] + 1 - h): slope +1 minus the number
//    of neighbors still >= h -> -1 / 0 / +1. Breakpoints: a[p], min(neighbors)+1, max(neighbors)+1,
//    so a peak's height is one of these 3 (each clamped to >= a[p]).
// 3. dp[j][p][q] after deciding positions 0..i: s[i-1] = p, s[i] = q (0 = valley, 1..3 = peak candidate),
//    j = peaks so far (capped at k). Valley i is settled when s[i+1] is chosen (both neighbors known).
// 4. Circle: enumerate s[0], s[1]; at the end settle valley n-1 (neighbors n-2, 0) and valley 0 (neighbors n-1, 1).
// Checked against brute force (random n <= 5).
import java.util.*;

public class MinOperationsToAchieveAtlestKpeaksII {
    private static final long INF = Long.MAX_VALUE / 4;
    private int n;
    private int[] a;
    private long[][] h; // h[i][s], s = 1..3

    public int minOperations(int[] nums, int k) {
        a = nums;
        n = a.length;
        h = new long[n][4];
        for (int i = 0; i < n; ++i) {
            long l = a[(i - 1 + n) % n];
            long r = a[(i + 1) % n];
            h[i][1] = a[i];
            h[i][2] = Math.max(a[i], Math.min(l, r) + 1);
            h[i][3] = Math.max(a[i], Math.max(l, r) + 1);
        }
        long best = INF;
        for (int x = 0; x < 4; ++x) {
            for (int y = 0; y < 4; ++y) {
                if (x > 0 && y > 0) {
                    continue;
                }
                best = Math.min(best, solve(k, x, y));
            }
        }
        return best >= INF ? -1 : (int) best;
    }

    private long solve(int k, int x, int y) {
        long[][][] dp = new long[k + 1][4][4];
        fill(dp);
        int c0 = Math.min(k, (x > 0 ? 1 : 0) + (y > 0 ? 1 : 0));
        dp[c0][x][y] = raise(0, x) + raise(1, y);
        for (int i = 1; i + 1 < n; ++i) {
            long[][][] nd = new long[k + 1][4][4];
            fill(nd);
            for (int j = 0; j <= k; ++j) {
                for (int p = 0; p < 4; ++p) {
                    for (int q = 0; q < 4; ++q) {
                        long cur = dp[j][p][q];
                        if (cur >= INF) {
                            continue;
                        }
                        for (int r = 0; r < 4; ++r) {
                            if (q > 0 && r > 0) {
                                continue;
                            }
                            long cost = cur + raise(i + 1, r);
                            if (q == 0) {
                                cost += valley(i, i - 1, p, i + 1, r);
                            }
                            int nj = Math.min(k, j + (r > 0 ? 1 : 0));
                            nd[nj][q][r] = Math.min(nd[nj][q][r], cost);
                        }
                    }
                }
            }
            dp = nd;
        }
        long res = INF;
        for (int p = 0; p < 4; ++p) {
            for (int q = 0; q < 4; ++q) {
                long cur = dp[k][p][q];
                if (cur >= INF) {
                    continue;
                }
                long cost = cur;
                if (n > 2) {
                    if (q > 0 && x > 0) {
                        continue;
                    }
                    if (q == 0) {
                        cost += valley(n - 1, n - 2, p, 0, x);
                    }
                    if (x == 0) {
                        cost += valley(0, n - 1, q, 1, y);
                    }
                } else {
                    // n == 2: both neighbors of 0 are 1 and vice versa
                    if (y == 0) {
                        cost += valley(1, 0, x, 0, x);
                    }
                    if (x == 0) {
                        cost += valley(0, 1, y, 1, y);
                    }
                }
                res = Math.min(res, cost);
            }
        }
        return res;
    }

    private long raise(int i, int s) {
        return s == 0 ? 0 : h[i][s] - a[i];
    }

    // cost of pushing valley t below its peak neighbors (l with status ls, r with status rs)
    private long valley(int t, int l, int ls, int r, int rs) {
        long low = INF;
        if (ls > 0) {
            low = Math.min(low, h[l][ls]);
        }
        if (rs > 0) {
            low = Math.min(low, h[r][rs]);
        }
        if (low >= INF) {
            return 0;
        }
        return Math.max(0, a[t] + 1 - low);
    }

    private void fill(long[][][] dp) {
        for (long[][] x : dp) {
            for (long[] y : x) {
                Arrays.fill(y, INF);
            }
        }
    }

    public static void main(String[] args) {
        MinOperationsToAchieveAtlestKpeaksII s = new MinOperationsToAchieveAtlestKpeaksII();
        System.out.println(s.minOperations(new int[]{1, 6, 9, 6, 2}, 2)); // 4
        System.out.println(s.minOperations(new int[]{2, 1, 2}, 1));       // 1
        System.out.println(s.minOperations(new int[]{3, 7, 3}, 2));       // -1
        System.out.println(s.minOperations(new int[]{4, 4, 1, 1}, 2));    // 4
    }
}
