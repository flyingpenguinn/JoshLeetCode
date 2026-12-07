// BW 12/5 Q4. Redo 2026-12-07 (contest: interval dp storing the best length -> WA).
// One cut separates the two halves -> prefix table + suffix table, push-style 0/1 knapsack on (count, sum):
// dp1[i][picked][s] = using a[0..i-1] (a[i] is next), can we pick `picked` numbers with sum s.
// dp2[i][picked][s] = using a[i..n-1], same question.
// even: dp1[i] & dp2[i] (cut at i); odd: dp1[i] & dp2[i+1] (a[i] is the ignored middle).
// Lesson: halves must match by equality -> store feasibility over the full key, not an optimum.
public class LongestMirrorSubsequence {
    private int range = 1000;
    private int max = 20;
    private int base = range + 2 * max;

    public int longestMirrorSubsequence(int[] a) {
        int n = a.length;
        boolean[][][] dp1 = new boolean[n + 1][n / 2 + 2][range + base + 10];
        dp1[0][0][base] = true;
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            for (int picked = 0; picked <= n / 2; ++picked) {
                for (int sum = -range; sum <= range; ++sum) {
                    int rsum = sum + base;
                    if (!dp1[i][picked][rsum]) {
                        continue;
                    }
                    dp1[i + 1][picked][rsum] = true;
                    dp1[i + 1][picked + 1][rsum + v] = true;
                }
            }
        }
        boolean[][][] dp2 = new boolean[n + 1][n / 2 + 2][range + base + 10];
        dp2[n][0][base] = true;
        for (int i = n - 1; i >= 0; --i) {
            int v = a[i];
            for (int picked = 0; picked <= n / 2; ++picked) {
                for (int sum = -range; sum <= range; ++sum) {
                    int rsum = sum + base;
                    if (!dp2[i + 1][picked][rsum]) {
                        continue;
                    }
                    dp2[i][picked][rsum] = true;
                    dp2[i][picked + 1][rsum + v] = true;
                }
            }
        }
        int res = 1;
        for (int i = 1; i < n; ++i) {
            for (int len = 1; len <= n / 2; ++len) {
                for (int sum = -range; sum <= range; ++sum) {
                    int rsum = sum + base;
                    if (dp1[i][len][rsum] && dp2[i][len][rsum]) {
                        res = Math.max(res, len + len);
                    }
                    if (dp1[i][len][rsum] && dp2[i + 1][len][rsum]) {
                        res = Math.max(res, len * 2 + 1);
                    }
                }
            }
        }
        return res;
    }
}
