import java.util.Arrays;

// 4132 (Biweekly 2026-12-05 Q3; contest: random shuffle -> TLE on no-answer tests). Redo after review.
// All positive -> sorted prefix sums strictly increase -> hit k at most once (at i).
// Fix: a bigger number later -> swap it into i (prefix i jumps over k).
// Else everything from i on equals v: swap a[0] (< v) with a[n-1]; every prefix shifts up by v - a[0] < v,
// so k lands strictly between two neighbours. No answer: sum == k, or all equal and k is a multiple <= sum.
public class ValidPrefixSumRearrangement {
    public int[] rearrangeArray(int[] a, long k) {
        int n = a.length;
        Arrays.sort(a);
        long allsum = 0;
        for (int ai : a) {
            allsum += ai;
        }
        if (a[0] == a[n - 1]) {
            if (k % a[0] == 0 && k <= allsum) {
                return new int[0];
            }
        }
        if (k == allsum) {
            return new int[0];
        }
        long psum = 0;
        for (int i = 0; i < n; ++i) {
            psum += a[i];
            if (psum == k) {
                if (a[n - 1] > a[i]) {
                    int tmp = a[i];
                    a[i] = a[n - 1];
                    a[n - 1] = tmp;
                } else {
                    int tmp = a[0];
                    a[0] = a[n - 1];
                    a[n - 1] = tmp;
                }
            }
        }
        return a;
    }
}
