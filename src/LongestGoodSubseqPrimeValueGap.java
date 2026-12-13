import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Weekly 532 Q3 (2026-12-12, zero AI). Sieve to 1e7 once (static), then O(n^2) LIS-style dp.
// Post-contest: look up isprime[diff] instead of primeset (384 ms -> 170 ms, no boxing).
public class LongestGoodSubseqPrimeValueGap {
    static class Prime {
        static boolean[] isprime = null;
        static Set<Integer> primeset = new HashSet<>();
        static List<Integer> primelist = new ArrayList<>();

        private static void getprimes() {
            Arrays.fill(isprime, true);
            isprime[0] = false;
            isprime[1] = false;
            int lim = isprime.length;
            for (long i = 2; i < lim; i++) {
                if (!isprime[(int) i]) {
                    continue;
                }
                for (long j = i * i; j < lim; j += i) {
                    isprime[(int) j] = false;
                }
            }
            for (int i = 0; i < isprime.length; i++) {
                if (isprime[i]) {
                    primelist.add(i);
                    primeset.add(i);
                }
            }
        }

        public static void init(int maxNum) {
            if (isprime == null) {
                isprime = new boolean[maxNum + 1];
                getprimes();
            }
        }
    }

    public int longestGoodSubsequence(int[] a) {
        Prime.init((int) 1e7);
        int n = a.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int res = 1;
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < i; ++j) {
                int diff = Math.abs(a[i] - a[j]);
                if (Prime.isprime[diff]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            res = Math.max(res, dp[i]);
        }
        return res;
    }
}
