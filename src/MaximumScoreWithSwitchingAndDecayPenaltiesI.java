import java.util.Arrays;

public class MaximumScoreWithSwitchingAndDecayPenaltiesI {
    public long maxScore(int[][] events, int[][] trans, int[] decay) {
        long res = Min;
        int n = events.length;
        dp = new long[n][4][n+1];
        for (int i = 0; i < n; ++i) {
            for(int j=0; j<4; ++j){
            Arrays.fill(dp[i][j], IMP);
            }
        }
        for (int st = 0; st < statelimit; ++st) {
            long cur = solve(0, st, 0, events, trans, decay);
            res = Math.max(res, cur);
        }
        return res;
    }

    private long IMP = (long) -1e16;
    private long Min = (long) -1e16;
    private int statelimit = 3;

    private long solve(int i, int state, int prelen, int[][] events, int[][] trans, int[] decay) {
        int n = events.length;
        if (i == n) {
            return 0;
        }
        if (dp[i][state][prelen] != IMP) {
            return dp[i][state][prelen];
        }
        long cur = events[i][state];
        long maxlater = Min;
        for (int nstate = 0; nstate < statelimit; ++nstate) {
            long later = Min;
            if (nstate != state) {
                int lost = (i == (n - 1)) ? 0 : -trans[state][nstate];
                long earned = solve(i + 1, nstate, 0, events, trans, decay);
                later = lost + earned;
            } else {
                long nprelen = prelen + 1;
                long lost = (i == n - 1) ? 0 : -decay[state] * nprelen;
                long earned = solve(i + 1, state, (int) nprelen, events, trans, decay);
                later = lost + earned;
            }
            maxlater = Math.max(maxlater, later);
        }
        long res = cur + maxlater;
        dp[i][state][prelen] = res;
        return res;
    }

     private long[][][] dp;
}
