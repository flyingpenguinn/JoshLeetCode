public class LongestMirrorSubsequence {
    public int longestMirrorSubsequence(int[] a) {
        int n = a.length;
        int H = n / 2;                 // each half has at most n/2 numbers
        int OFF = 20 * H;              // |sum of h numbers| <= 20 * h
        int W = 2 * OFF + 1;
        // pre[i][h][s]: can we pick exactly h numbers from a[0..i) with sum s - OFF
        boolean[][][] pre = new boolean[n + 1][H + 1][W];
        pre[0][0][OFF] = true;
        for (int i = 0; i < n; ++i) {
            for (int h = 0; h <= H; ++h) {
                for (int s = 0; s < W; ++s) {
                    if (!pre[i][h][s]) {
                        continue;
                    }
                    pre[i + 1][h][s] = true;                 // skip a[i]
                    if (h + 1 <= H) {
                        pre[i + 1][h + 1][s + a[i]] = true;  // take a[i]
                    }
                }
            }
        }
        // suf[i][h][s]: same, but from a[i..n), filled right to left
        boolean[][][] suf = new boolean[n + 1][H + 1][W];
        suf[n][0][OFF] = true;
        for (int i = n - 1; i >= 0; --i) {
            for (int h = 0; h <= H; ++h) {
                for (int s = 0; s < W; ++s) {
                    if (!suf[i + 1][h][s]) {
                        continue;
                    }
                    suf[i][h][s] = true;
                    if (h + 1 <= H) {
                        suf[i][h + 1][s + a[i]] = true;
                    }
                }
            }
        }
        int res = 1;                   // length 1 is always a mirror
        for (int cut = 0; cut <= n; ++cut) {
            for (int h = 1; h <= H; ++h) {
                for (int s = 0; s < W; ++s) {
                    if (!pre[cut][h][s]) {
                        continue;
                    }
                    // even: left half in a[0..cut), right half in a[cut..n)
                    if (suf[cut][h][s]) {
                        res = Math.max(res, 2 * h);
                    }
                    // odd: a[cut] is the middle, right half in a[cut+1..n)
                    if (cut < n && suf[cut + 1][h][s]) {
                        res = Math.max(res, 2 * h + 1);
                    }
                }
            }
        }
        return res;
    }
}
