// Daily 2026-12-08: 3892 variant (circular, +1 or -1 per operation, n <= 100), at least k peaks.
//
// TODO(Josh): coach reference, NOT my solution. Way out of our league for now (harder than a usual Q4).
//   Optional Q4+: rewrite it myself from scratch when I'm fresh. Notes: families/dp/dp-on-value.md
//   ("piecewise-linear cost -> candidates at breakpoints").
//
// History:
//   v1 (peak height in {a[p], min(nb)+1, max(nb)+1}) WA on [-67,30,35,-83,-1,9,-59,7,-13], k=4 (98 vs 90):
//      two peaks sharing a valley couple through max/min, so the breakpoints propagate along the chain.
//   v2 decided valley values, broke the circle at position 0 or 1 and enumerated its value: AC, 2694 ms.
//   v3 (this one): break the circle at a non-peak that keeps its ORIGINAL value -> no value enumeration.
//
// 1. Peaks only go up, non-peaks only go down. Given the final values of its two neighbors, a peak p costs
//    max(0, max(left, right) + 1 - a[p]). Two adjacent non-peaks impose nothing on each other.
// 2. Every final non-peak value can be taken from G = {a[t], a[t] - 1} (breakpoints of the piecewise-linear
//    cost: own value, "just below a peak", equal to another valley).
// 3. Some optimal solution leaves at least one non-peak unchanged. If every non-peak were lowered by >= 1,
//    raise all of them by 1: non-peak cost drops by (#non-peaks), each peak's cost rises by at most 1, and
//    #peaks <= #non-peaks (no two peaks are adjacent). Not worse; repeat until one is back at its original.
//    So: for each b, rotate so b is position 0, a non-peak with value a[b] (cost 0), and run the chain DP once.
// 4. Chain DP, left to right. V[j][c]: i is a non-peak with value G[c], j peaks so far (capped at k), every
//    peak before i already paid. P[j][c]: i is a peak whose left neighbor has value G[c]; paid when its right
//    neighbor's value is chosen. P -> V: prefix min (cl <= c2) and suffix min (cl > c2). A peak at n-1 is
//    paid against position 0's value at the end.
//    O(n * n * k * |G|), about 1e8 at n = 100.
// Checked against brute force (random n <= 5), against v2 on larger random arrays, and the WA case above.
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
        TreeSet<Long> set = new TreeSet<>();
        for (int x : nums) {
            set.add((long) x);
            set.add((long) x - 1);
        }
        long[] g = new long[set.size()];
        int m = 0;
        for (long x : set) {
            g[m++] = x;
        }
        Map<Long, Integer> idx = new HashMap<>();
        for (int c = 0; c < m; ++c) {
            idx.put(g[c], c);
        }
        long[][] v = new long[k + 1][m];
        long[][] p = new long[k + 1][m];
        long[][] nv = new long[k + 1][m];
        long[][] np = new long[k + 1][m];
        long[] pre = new long[m];
        long[] suf = new long[m + 1];
        int[] a = new int[n];
        long best = INF;
        for (int b = 0; b < n; ++b) {
            for (int i = 0; i < n; ++i) {
                a[i] = nums[(b + i) % n];
            }
            int c0 = idx.get((long) a[0]);
            fill(v);
            fill(p);
            v[0][c0] = 0;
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
                        // non-peak -> peak
                        int nj = Math.min(k, j + 1);
                        for (int c = 0; c < m; ++c) {
                            np[nj][c] = Math.min(np[nj][c], v[j][c]);
                        }
                    }
                    // peak (at i, left value g[cl]) -> non-peak at i+1 with value g[c2]: pay the peak
                    suf[m] = INF;
                    for (int c = 0; c < m; ++c) {
                        pre[c] = Math.min(c > 0 ? pre[c - 1] : INF, p[j][c]);
                    }
                    if (pre[m - 1] >= INF) {
                        continue;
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
        return best >= INF ? -1 : (int) best;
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
