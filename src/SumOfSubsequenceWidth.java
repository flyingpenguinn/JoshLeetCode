import java.util.Arrays;

public class SumOfSubsequenceWidth {
    // LC 891, redo 2026-12-22. Sum of widths = sum of max - sum of min, so count each a[i] by itself.
    // Order does not matter for a subset, so sort. a[i] is the max of 2^i subsets and the min of 2^(n-1-i) subsets.
    // Equal values: ties are broken by sorted index, so every subset has exactly one max and one min.
    public int sumSubseqWidths(int[] a) {
        int n = a.length;
        Arrays.sort(a);
        long res = 0;
        for (int i = 0; i < n; ++i) {
            long nonsmaller = n - 1 - i;
            long nonsmsubset = pow(2, nonsmaller);
            long asmin = a[i] * nonsmsubset;
            asmin %= Mod;
            long nonbigger = i;
            long nonbiggersubset = pow(2, nonbigger);
            long asmax = a[i] * nonbiggersubset;
            asmax %= Mod;
            res += asmax;
            res -= asmin;
            res %= Mod;
        }
        if (res < 0) {
            res += Mod;
        }
        return (int) res;
    }

    private long Mod = (long) (1e9 + 7);

    private long pow(long base, long n) {
        if (n == 0) {
            return 1L;
        }
        long half = pow(base, n / 2);
        long res = half * half;
        res %= Mod;
        if (n % 2 == 1) {
            res *= base;
            res %= Mod;
        }
        return res;
    }
}

class SumOfSubsequenceWidthRunningSum {

    // sort then for each its sum of all aj...ai for j<i. the ... are powers of 2
    // subsequence problems are subset problems, we can sort them first
    // naively, for each i, we find numbers j< it and all numbers in between to count. sorting makes getting all numbers in between easier
    int MOD = 1000000007;

    public int sumSubseqWidths(int[] a) {
        long Mod = 1000000007;
        Arrays.sort(a);
        int n = a.length;
        long r = 0;
        long basesum = 1L; // base == 1+2+4+....
        long presum = a[0];// presum == a[i-1]+a[i-2]*2+a[i-3]*4+....
        for (int i = 1; i < n; i++) {
            long cur = (a[i] * basesum - presum) % Mod;
            if (cur < 0) {
                cur += Mod;
            }
            presum = presum * 2 + a[i];
            presum %= Mod;
            basesum = basesum * 2 + 1;
            basesum %= Mod;
            r += cur;
            r %= Mod;
        }
        return (int) r;
    }
}
