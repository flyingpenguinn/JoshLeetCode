// Daily 2026-12-08: 3892 variant (circular, +1 or -1 per operation, n <= 100), at least k peaks.
//
// TODO(Josh): coach reference, NOT my solution. Way out of our league for now (harder than a usual Q4).
//   Optional Q4+: rewrite it myself from scratch when I'm fresh. Notes: families/dp/dp-on-value.md
//   ("piecewise-linear cost -> candidates at breakpoints").
//
// v1 (peak height in {a[p], min(nb)+1, max(nb)+1}) got WA on [-67,30,35,-83,-1,9,-59,7,-13], k=4 (98 vs 90):
//   two peaks sharing a valley couple through max/min, so the breakpoints propagate along the chain.
//
// v2 (this one): decide the VALLEY values instead of the peak heights.
// 1. Peaks only go up, non-peaks only go down. Given the final values of its two neighbors, a peak p costs
//    max(0, max(left, right) + 1 - a[p]). Two adjacent non-peaks impose nothing on each other.
// 2. Every final valley value can be taken from G = {a[t], a[t] - 1} (breakpoints of the piecewise-linear
//    cost: own value, "just below a peak", and equal to another valley). Brute-force checked.
// 3. Walk left to right. V[j][c]: i is a non-peak with value G[c], j peaks so far (capped at k), every peak
//    before i is already paid. P[j][c]: i is a peak whose left neighbor has value G[c]; it is paid when its
//    right neighbor's value is chosen. P -> V uses prefix min (cl <= c2) and suffix min (cl > c2).
// 4. Circle: position 0 or 1 is a non-peak, so run twice (array as is, and rotated by 1) with position 0 a
//    non-peak; enumerate its value c0, and pay a peak at n-1 against c0 at the end.
// Checked against brute force (random n <= 5) and the WA case above.
import java.util.*;

public class MinOperationsToAchieveAtlestKpeaksII {
    private static final long INF = Long.MAX_VALUE / 4;

    public int minOperations(int[] nums, int k) {
        int n = nums.length;
        if (k == 0) {
            return 0;
        }
        if (k > n / 2) {
            return -1;
        }
        int[] rot = new int[n];
        for (int i = 0; i < n; ++i) {
            rot[i] = nums[(i + 1) % n];
        }
        long res = Math.min(solve(nums, k), solve(rot, k));
        return res >= INF ? -1 : (int) res;
    }

    // position 0 is a non-peak
    private long solve(int[] a, int k) {
        int n = a.length;
        TreeSet<Long> set = new TreeSet<>();
        for (int x : a) {
            set.add((long) x);
            set.add((long) x - 1);
        }
        long[] g = new long[set.size()];
        int m = 0;
        for (long x : set) {
            g[m++] = x;
        }
        long best = INF;
        // allocate once, reuse for every c0 and every step (allocating per step was ~2.7 s)
        long[][] v = new long[k + 1][m];
        long[][] p = new long[k + 1][m];
        long[][] nv = new long[k + 1][m];
        long[][] np = new long[k + 1][m];
        long[] pre = new long[m];
        long[] suf = new long[m + 1];
        for (int c0 = 0; c0 < m; ++c0) {
            if (g[c0] > a[0]) {
                break;
            }
            fill(v);
            fill(p);
            v[0][c0] = a[0] - g[c0];
            for (int i = 0; i + 1 < n; ++i) {
                long x = a[i + 1];
                fill(nv);
                fill(np);
                int maxJ = Math.min(k, (i + 1) / 2 + 1); // positions 0..i hold at most this many peaks
                for (int j = 0; j <= maxJ; ++j) {
                    // non-peak -> non-peak: no constraint between them
                    long mn = INF;
                    for (int c = 0; c < m; ++c) {
                        mn = Math.min(mn, v[j][c]);
                    }
                    if (mn < INF) {
                        for (int c2 = 0; c2 < m && g[c2] <= x; ++c2) {
                            nv[j][c2] = Math.min(nv[j][c2], mn + x - g[c2]);
                        }
                    }
                    // non-peak -> peak
                    int nj = Math.min(k, j + 1);
                    for (int c = 0; c < m; ++c) {
                        np[nj][c] = Math.min(np[nj][c], v[j][c]);
                    }
                    // peak (at i, left value g[cl]) -> non-peak at i+1 with value g[c2]: pay the peak
                    suf[m] = INF;
                    for (int c = 0; c < m; ++c) {
                        pre[c] = Math.min(c > 0 ? pre[c - 1] : INF, p[j][c]);
                    }
                    for (int c = m - 1; c >= 0; --c) {
                        long cur = p[j][c] >= INF ? INF : p[j][c] + Math.max(0, g[c] + 1 - a[i]);
                        suf[c] = Math.min(suf[c + 1], cur);
                    }
                    for (int c2 = 0; c2 < m && g[c2] <= x; ++c2) {
                        long viaLow = pre[c2] >= INF ? INF : pre[c2] + Math.max(0, g[c2] + 1 - a[i]);
                        long cand = Math.min(viaLow, suf[c2 + 1]);
                        if (cand < INF) {
                            nv[j][c2] = Math.min(nv[j][c2], cand + x - g[c2]);
                        }
                    }
                }
                long[][] t = v;
                v = nv;
                nv = t;
                t = p;
                p = np;
                np = t;
            }
            for (int c = 0; c < m; ++c) {
                best = Math.min(best, v[k][c]);
                if (p[k][c] < INF) {
                    best = Math.min(best, p[k][c] + Math.max(0, Math.max(g[c], g[c0]) + 1 - a[n - 1]));
                }
            }
        }
        return best;
    }

    private void fill(long[][] dp) {
        for (long[] x : dp) {
            Arrays.fill(x, INF);
        }
    }

    public static void main(String[] args) {
        MinOperationsToAchieveAtlestKpeaksII s = new MinOperationsToAchieveAtlestKpeaksII();
        System.out.println(s.minOperations(new int[]{1, 6, 9, 6, 2}, 2)); // 4
        System.out.println(s.minOperations(new int[]{2, 1, 2}, 1));       // 1
        System.out.println(s.minOperations(new int[]{3, 7, 3}, 2));       // -1
        System.out.println(s.minOperations(new int[]{4, 4, 1, 1}, 2));    // 4
        System.out.println(s.minOperations(new int[]{-67, 30, 35, -83, -1, 9, -59, 7, -13}, 4)); // 90
    }
}
