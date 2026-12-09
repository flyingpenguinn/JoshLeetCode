import java.util.HashSet;
import java.util.Set;

/*
LC#805
In a given integer array A, we must move every element of A to either list B or list C. (B and C initially start empty.)

Return true if and only if after such a move, it is possible that the average value of B is equal to the average value of C, and B and C are both non-empty.

Example :
Input:
[1,2,3,4,5,6,7,8]
Output: true
Explanation: We can split the array into [1,4,5,8] and [2,3,6,7], and both of them have the average of 4.5.
Note:

The length of A will be in the range [1, 30].
A[i] will be in the range of [0, 10000].
 */
// redo 2026-12-09 (push-style DP series): sumA/lenA = S/n.
// dp[pick] = set of sums reachable by picking exactly `pick` numbers among a[0..i).
// pick loops backward (0/1 knapsack: dp[pick] must still be last round's when read).
// only sizes <= n/2 needed (complement covers the rest). one WA first: pick looped forward.
public class SplitArrayWithSameAverage {
    public boolean splitArraySameAverage(int[] a) {
        int n = a.length;
        int allsum = 0;
        for (int ai : a) {
            allsum += ai;
        }
        Set<Integer>[] dp = new HashSet[n / 2 + 1];
        for (int i = 0; i <= n / 2; ++i) {
            dp[i] = new HashSet<>();
        }
        dp[0].add(0);
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            for (int pick = n / 2 - 1; pick >= 0; --pick) {
                for (int oldv : dp[pick]) {
                    int newv = oldv + v;
                    if (newv * n == allsum * (pick + 1)) {
                        return true;
                    }
                    dp[pick + 1].add(newv);
                }
            }
        }
        return false;
    }
}

// same push-style dp with a boolean table instead of HashSet: dp[pick][sum].
// O(n * n/2 * S) = 30 * 15 * 3e5 ~ 1.35e8 simple checks, fine.
class SplitArraySameAverageBoolDp {
    public boolean splitArraySameAverage(int[] a) {
        int n = a.length;
        int allsum = 0;
        for (int ai : a) {
            allsum += ai;
        }
        boolean[][] dp = new boolean[n / 2 + 1][allsum + 1];
        dp[0][0] = true;
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            for (int pick = n / 2 - 1; pick >= 0; --pick) {
                for (int oldv = 0; oldv + v <= allsum; ++oldv) {
                    if (!dp[pick][oldv]) {
                        continue;
                    }
                    int newv = oldv + v;
                    if (newv * n == allsum * (pick + 1)) {
                        return true;
                    }
                    dp[pick + 1][newv] = true;
                }
            }
        }
        return false;
    }
}
