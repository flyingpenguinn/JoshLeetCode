import java.util.Arrays;

// Weekly 530 Q3 (2026-11-28, virtual, zero AI, ~21 min). At most one digital billboard, which needs 2*gap on BOTH sides.
// State (i, usedig, digused): usedig = "the next billboard must be digital". After a normal one, jump 2*gap and promise,
// so the digital one's left-side constraint is met by the jump.
// Post-contest cleanup: when usedig == 1, no normal billboard (breaking the promise is covered by the gap-jump path).
// Cleaner alternative: enumerate the digital one, boost*rev[i] + pre[last <= a[i]-2gap] + suf[first >= a[i]+2gap].
public class MaxBillboardRevenue {
    private long[][][] dp;

    public long maxRevenue(int[] a, int[] rev, int gap, int boost) {
        int n = a.length;
        dp = new long[n][2][2];
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < 2; ++j) {
                Arrays.fill(dp[i][j], -1);
            }
        }
        // starting from i, must use dig at next pos or not, and whether we used dig
        long way0 = solve(a, 0, 0, 0, rev, gap, boost);
        long way1 = solve(a, 0, 1, 0, rev, gap, boost);
        long res = Math.max(way0, way1);
        return res;
    }

    private long solve(int[] a, int i, int usedig, int digused, int[] rev, int gap, long boost) {
        int n = a.length;
        if (i == n) {
            return 0;
        }
        if (dp[i][usedig][digused] != -1) {
            return dp[i][usedig][digused];
        }
        long res = solve(a, i + 1, usedig, digused, rev, gap, boost);
        int next = binary(a, a[i] + gap);
        long crev = rev[i];
        long way0 = 0;
        if (usedig == 0) {
            way0 = crev + solve(a, next, 0, digused, rev, gap, boost);
        }

        long way1 = 0;
        if (usedig == 1) {
            int nextdig = binary(a, a[i] + 2 * gap);
            long boosted = boost * crev;
            way1 = boosted + solve(a, nextdig, 0, 1, rev, gap, boost);
        }
        long way2 = 0;
        if (digused == 0) {
            int nextdig = binary(a, a[i] + 2 * gap);
            way2 = crev + solve(a, nextdig, 1, 1, rev, gap, boost);
        }
        res = Math.max(res, Math.max(way0, Math.max(way1, way2)));
        dp[i][usedig][digused] = res;
        return res;
    }

    private int binary(int[] a, int t) {
        int l = 0;
        int u = a.length - 1;
        while (l <= u) {
            int mid = l + (u - l) / 2;
            if (a[mid] >= t) {
                u = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return l;
    }
}
