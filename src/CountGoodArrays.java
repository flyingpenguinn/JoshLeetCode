import java.util.Arrays;

public class CountGoodArrays {
    long mod = (long) (1e9 + 7);
    private static long[][] dp;

    public int countGoodArrays(int[] a) {
        if (dp == null) {
            dp = new long[100001][101];
        }
        int n = a.length;
        for (int i = 0; i < n; ++i) {
            Arrays.fill(dp[i], -1);
        }
        long res = 0;
        for (int cand = 1; cand <= a[0]; ++cand) {
            long cur = solve(a, 1, cand);
            res += cur;
            res %= mod;
        }
        return (int) res;
    }

    private long solve(int[] a, int i, int pre) {
        int n = a.length;
        if(i==n){
            return 1L;
        }
        if (dp[i][pre] != -1) {
            return dp[i][pre];
        }
        long way1 = 0;
        if (pre - 1 <= a[i] && pre - 1 >= 1) {
            way1 = solve(a, i + 1, pre - 1);
        }
        long way2 = 0;
        if (pre <= a[i] && pre >= 1) {
            way2 = solve(a, i + 1, pre);
        }
        long way3 = 0;
        if (pre + 1 <= a[i]) {
            way3 = solve(a, i + 1, pre + 1);
        }
        long res = way1 + way2;
        res %= mod;
        res += way3;
        res %= mod;
        dp[i][pre] = res;
        return res;
    }
}
