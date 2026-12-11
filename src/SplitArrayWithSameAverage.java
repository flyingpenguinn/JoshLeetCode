import java.util.*;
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

// redo 2026-12-11: meet in the middle + mean shift. b[i] = n*a[i] - S, find a non-empty proper subset with sum 0.
// left half: map sum -> masks (so the "full left + full right" pick can be rejected); right half: look up -sum.
// one-side-only zero sums checked separately (2 WA: missed them at first).
class SplitArraySameAverageMitm {
    public boolean splitArraySameAverage(int[] a) {
        int n = a.length;
        if (n == 1) {
            return false;
        }
        int allsum = 0;
        for (int ai : a) {
            allsum += ai;
        }
        int[] b = new int[n];
        for (int i = 0; i < n; ++i) {
            b[i] = n * a[i] - allsum;
        }
        Map<Integer, List<Integer>> first = new HashMap<>();
        int half = n / 2;
        for (int st = 1; st < (1 << half); ++st) {
            int sum = 0;
            for (int i = 0; i < half; ++i) {
                if (((st >> i) & 1) == 1) {
                    sum += b[i];
                }
            }
            if (sum == 0) {
                return true;
            }
            first.computeIfAbsent(sum, p -> new ArrayList<>()).add(st);
        }
        int rem = n - half;
        for (int st = 1; st < (1 << rem); ++st) {
            int sum = 0;
            for (int i = half; i < n; ++i) {
                int sti = i - half;
                if (((st >> sti) & 1) == 1) {
                    sum += b[i];
                }
            }
            if (sum == 0) {
                return true;
            }
            List<Integer> cfirst = first.getOrDefault(-sum, List.of());
            if (cfirst.size() > 1) {
                return true;
            } else if (cfirst.size() == 1) {
                int otherst = cfirst.get(0);
                int full = (st << half) + otherst;
                if (full + 1 != (1 << n)) {
                    return true;
                }
            }
        }
        return false;
    }
}
