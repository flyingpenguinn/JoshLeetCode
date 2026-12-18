import java.util.Arrays;

// 3500. Josh's first own solve, daily 2026-12-17.
// Trick (M16): sum of i * C_i = sum over segment starts of suffix cost, so the k*i term is paid when a segment opens.
public class MinCosToDivideArrayIntoSubarrays {
    public long minimumCost(int[] a, int[] cost, int k) {
        int n = a.length;
        long[] pa = new long[n];
        long[] pc = new long[n];
        long[] sufc = new long[n];
        for(int i=0; i<n; ++i){
            pa[i] = (i==0?0: pa[i-1]) + a[i];
            pc[i] = (i==0?0: pc[i-1]) + cost[i];
        }
        for(int i=n-1; i>=0; --i){
            sufc[i] = (i==n-1? 0: sufc[i+1]) + cost[i];
        }
        long[] dp = new long[n+1];
        long Max = (long)1e18;

        Arrays.fill(dp, Max);
        dp[n] = 0;
        for(int i=n-1; i>=0; --i){
            for(int j=i; j<n; ++j){
                long cur = pa[j]*(pc[j]-(i==0?0:pc[i-1])) + k* sufc[i] + dp[j+1];
                dp[i] = Math.min(dp[i], cur);
            }
        }
        return dp[0];
    }
}

// 2025-03 version: not Josh's own code (reference copied at the time).
class MinCosToDivideArrayIntoSubarraysReference {

    public long minimumCost(int[] nums, int[] cost, int K) {
        int n = nums.length;

        // Build prefix sums (1-based)
        long[] sn = new long[n + 1];  // sn[i] = sum of nums[0..i-1]
        long[] sc = new long[n + 1];  // sc[i] = sum of cost[0..i-1]
        for (int i = 1; i <= n; i++) {
            sn[i] = sn[i - 1] + nums[i - 1];
            sc[i] = sc[i - 1] + cost[i - 1];
        }

        // We'll use a DP array f[i]: the minimum cost to partition the first i elements
        // (i.e., nums[0..i-1]) according to the rearranged cost formula.
        final long INF = (long) 1e18;
        long[] f = new long[n + 1];
        for (int i = 0; i <= n; i++) {
            f[i] = INF;
        }
        f[0] = 0;

        // Fill f[i] in O(n^2)
        // for each i, we consider the "last cut" at position j in [0..i).
        for (int i = 1; i <= n; i++) {
            for (int j = 0; j < i; j++) {
                // t = sn[i] * (sc[i] - sc[j]) + K * (sc[n] - sc[j])
                long t = sn[i] * (sc[i] - sc[j]) + (long) K * (sc[n] - sc[j]);
                f[i] = Math.min(f[i], f[j] + t);
            }
        }

        return f[n];
    }


}
