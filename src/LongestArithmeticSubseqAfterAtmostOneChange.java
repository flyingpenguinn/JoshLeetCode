// 3872. Longest Arithmetic Subarray after changing at most one element. Daily 2026-12-17 (Josh, iPad, 1 WA: way4 missing).
// Work on the difference array: changing a[p] only changes diff[p-1] and diff[p], keeping their sum. For each diff
// index i: extend the run ending at i-1 or starting at i+1 by one free diff (way1/way2); or change the element so two
// diffs both equal the left run's value (way3) or the right run's (way4), possibly joining a run on the other side.
// Answer = longest diff length + 1. O(n). Brute-force check: 20000 random arrays, bad = 0.
public class LongestArithmeticSubseqAfterAtmostOneChange {
    public int longestArithmetic(int[] a) {
        int n = a.length;
        int[] diff = new int[n - 1];
        for (int i = 0; i + 1 < n; ++i) {
            diff[i] = a[i + 1] - a[i];
        }
        --n;
        int[] left = new int[n];
        int i = 0;
        while (i < n) {
            int j = i;
            while (j < n && diff[j] == diff[i]) {
                ++j;
            }
            for (int k = i; k < j; ++k) {
                left[k] = j - k;
            }
            i = j;
        }
        int[] right = new int[n];
        i = n - 1;
        while (i >= 0) {
            int j = i;
            while (j >= 0 && diff[j] == diff[i]) {
                --j;
            }
            for (int k = i; k > j; --k) {
                right[k] = k - j;
            }
            i = j;
        }
        int res = 0;
        for (i = 0; i < n; ++i) {
            int llen = i == 0 ? 0 : right[i - 1];
            int rlen = i == n - 1 ? 0 : left[i + 1];
            int way1 = llen + 1;
            int way2 = rlen + 1;
            int way3 = 0;
            if (i + 1 < n && i - 1 >= 0 && diff[i + 1] + diff[i] == 2 * diff[i - 1]) {
                way3 = llen + 2;
            }
            if (i + 2 < n && i - 1 >= 0 && diff[i + 2] == diff[i - 1]) {
                way3 += left[i + 2];
            }
            int way4 = 0;
            if (i + 1 < n && i - 1 >= 0 && diff[i - 1] + diff[i] == 2 * diff[i + 1]) {
                way4 = rlen + 2;
            }
            if (i - 2 >= 0 && i + 1 < n && diff[i - 2] == diff[i + 1]) {
                way4 += right[i - 2];
            }
            int cur = Math.max(way1, Math.max(way2, Math.max(way3, way4)));
            res = Math.max(res, cur);
        }
        return res + 1;
    }
}

// 2026-03 contest version (AK), same idea with inclen / declen.
class LongestArithmeticSubseqAfterAtmostOneChangeContest {
    public int longestArithmetic(int[] a) {
        int n = a.length;
        int[] diff = new int[n - 1];
        for (int i = 1; i < n; ++i) {
            diff[i - 1] = a[i] - a[i - 1];
        }
        int dn = diff.length;
        int[] inclen = new int[dn];
        inclen[0] = 1;
        for (int i = 1; i < dn; ++i) {
            inclen[i] = diff[i] == diff[i - 1] ? inclen[i - 1] + 1 : 1;
        }
        int[] declen = new int[dn];
        declen[dn - 1] = 1;
        for (int i = dn - 2; i >= 0; --i) {
            declen[i] = diff[i] == diff[i + 1] ? declen[i + 1] + 1 : 1;
        }
        int res = 0;
        for (int i = 0; i < n - 1; ++i) {
            res = Math.max(inclen[i], res);
            res = Math.max(declen[i], res);
            if (i - 1 >= 0 && diff[i] != diff[i - 1]) {
                res = Math.max(res, inclen[i - 1] + 1);
            }
            if (i + 1 < dn && diff[i] != diff[i + 1]) {
                res = Math.max(res, declen[i + 1] + 1);
            }
            if (i - 1 >= 0 && i + 1 < dn && diff[i] + diff[i + 1] == 2 * diff[i - 1]) {
                res = Math.max(res, inclen[i - 1] + 2);
                if (i + 2 < dn && diff[i + 2] == diff[i - 1]) {
                    res = Math.max(res, inclen[i - 1] + 2 + declen[i + 2]);
                }
            }
            if (i - 1 >= 0 && i + 1 < dn && diff[i] + diff[i - 1] == 2 * diff[i + 1]) {
                res = Math.max(res, declen[i + 1] + 2);
                if (i - 2 >= 0 && diff[i - 2] == diff[i + 1]) {
                    res = Math.max(res, declen[i + 1] + 2 + inclen[i - 2]);
                }
            }

        }
        return res + 1;
    }
}
