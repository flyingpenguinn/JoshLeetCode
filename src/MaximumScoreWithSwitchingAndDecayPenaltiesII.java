import java.util.Arrays;

public class MaximumScoreWithSwitchingAndDecayPenaltiesII {
    // CAN'T DO YET. LC 4152, accepted 2026-12-22 with a reference solution, NOT my own solve: I got to the segment formula, the Li Chao tree
    // was explained to me. TODO: learn Li Chao tree / convex hull trick, then redo from scratch.
    //
    // 1. Settle a whole stay at once, so no prelen in the state. Staying in s from step i to step j costs
    //    d * (1 + 2 + ... + (j - i)) = d * (j - i) * (j - i + 1) / 2, where d = decay[s].
    // 2. dp[j][s] = best score with step j in state s
    //             = max over i <= j of enter[i] + P[j] - P[i - 1] - d * (j - i) * (j - i + 1) / 2
    //    enter[i] = best score before step i after paying the switch into s (0 when i = 0).
    // 3. Expand: only j: P[j] - d * (j * j + j) / 2
    //            only i: B = enter[i] - P[i - 1] - d * (i * i - i) / 2
    //            mixed:  d * i * j
    //    For a fixed i, B + (d * i) * j is a line in j. So: add lines, ask for the highest line at x = j.
    // O(n log n)
    public long maxScore(int[][] events, int[][] trans, int[] decay) {
        int n = events.length;
        LiChao[] trees = new LiChao[STATES];
        for (int s = 0; s < STATES; ++s) {
            trees[s] = new LiChao(n);
        }
        long[] before = new long[STATES]; // P[j - 1] for each state
        long[] dp = new long[STATES];     // dp of step j - 1
        for (int j = 0; j < n; ++j) {
            long[] ndp = new long[STATES];
            for (int s = 0; s < STATES; ++s) {
                long d = decay[s];
                long enter = j == 0 ? 0 : Long.MIN_VALUE;
                for (int t = 0; j > 0 && t < STATES; ++t) {
                    if (t != s) {
                        enter = Math.max(enter, dp[t] - trans[t][s]);
                    }
                }
                // a stay that starts at step j
                trees[s].add(d * j, enter - before[s] - d * j * (j - 1) / 2);
                long sum = before[s] + events[j][s];
                ndp[s] = sum - d * j * (j + 1) / 2 + trees[s].query(j);
                before[s] = sum;
            }
            dp = ndp;
        }
        return Arrays.stream(dp).max().getAsLong();
    }

    private static final int STATES = 3;

    // Segment tree over x = 0..n-1. Each node keeps one line y = k * x + b.
    private static class LiChao {
        private final int n;
        private final long[] k;
        private final long[] b;

        LiChao(int n) {
            this.n = n;
            k = new long[4 * n];
            b = new long[4 * n];
            Arrays.fill(b, Long.MIN_VALUE / 4); // "no line": loses to every real line
        }

        void add(long nk, long nb) {
            int node = 1;
            int l = 0;
            int r = n - 1;
            while (true) {
                int mid = (l + r) / 2;
                // the winner at mid stays in this node
                if (nk * mid + nb > k[node] * mid + b[node]) {
                    long tk = k[node];
                    long tb = b[node];
                    k[node] = nk;
                    b[node] = nb;
                    nk = tk;
                    nb = tb;
                }
                // two lines cross at most once, so the loser can only win on one side
                if (l == r || nk == k[node]) {
                    return;
                }
                if (nk < k[node]) { // flatter: only on the left
                    node = 2 * node;
                    r = mid;
                } else {            // steeper: only on the right
                    node = 2 * node + 1;
                    l = mid + 1;
                }
            }
        }

        long query(int x) {
            long res = Long.MIN_VALUE;
            int node = 1;
            int l = 0;
            int r = n - 1;
            while (true) {
                res = Math.max(res, k[node] * x + b[node]);
                if (l == r) {
                    return res;
                }
                int mid = (l + r) / 2;
                if (x <= mid) {
                    node = 2 * node;
                    r = mid;
                } else {
                    node = 2 * node + 1;
                    l = mid + 1;
                }
            }
        }
    }
}
