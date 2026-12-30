import java.util.*;

// LC 4157. 2026-12-29: written after a walkthrough, not solved independently. Redo later.
// A swap = bring x to i + where does x come from. x must be within 1 of a neighbor of i.
// The answer segment contains 0, 1 or 2 of the moved positions.
public class LongestStableSubarrayAfterOneSwap {
    private int[] a, s, e;
    private int n;

    public int maxLengthSubarray(int[] nums) {
        a = nums;
        n = a.length;
        s = new int[n];
        e = new int[n];
        Map<Integer, Integer> first = new HashMap<>();
        Map<Integer, Integer> last = new HashMap<>();
        for (int i = 0; i < n; ++i) {
            s[i] = i > 0 && ok(a[i - 1], a[i]) ? s[i - 1] : i;
            first.putIfAbsent(a[i], i);
            last.put(a[i], i);
        }
        int res = 0;
        // 0 moved positions inside: no swap needed
        for (int i = n - 1; i >= 0; --i) {
            e[i] = i < n - 1 && ok(a[i], a[i + 1]) ? e[i + 1] : i;
            res = Math.max(res, e[i] - i + 1);
        }
        // 1 moved position inside: bring x to i, stop at j
        for (int i = 0; i < n; ++i) {
            for (int q = i - 1; q <= i + 1; q += 2) {
                if (q < 0 || q >= n) continue;
                for (int x = a[q] - 1; x <= a[q] + 1; ++x) {
                    if (!first.containsKey(x)) continue;
                    res = Math.max(res, len(i, first.get(x)));
                    res = Math.max(res, len(i, last.get(x)));
                }
            }
        }
        // 2 moved positions inside: go through j
        // i is next to a break, j is in the same run or one step outside, so O(n) pairs in total
        for (int p = 0; p < n; p = e[p] + 1) {
            int q = e[p];
            int[] c = {p - 1, p, q, q + 1};
            for (int i : c) {
                for (int j = p - 1; j <= q + 1; ++j) {
                    res = Math.max(res, both(i, j));
                }
            }
        }
        return res;
    }

    private int len(int i, int j) {
        int x = a[j], l = i, r = i;
        if (i > 0 && ok(a[i - 1], x)) l = s[i - 1];
        if (i < n - 1 && ok(x, a[i + 1])) r = e[i + 1];
        if (j < i) l = Math.max(l, j + 1);
        if (j > i) r = Math.min(r, j - 1);
        return r - l + 1;
    }

    private int both(int i, int j) {
        if (i > j) return both(j, i);
        if (i < 0 || j >= n || i == j) return 0;
        swap(i, j);
        int res = 0;
        if (ok(a[i], a[i + 1]) && ok(a[j - 1], a[j]) && e[i + 1] >= j - 1) {
            int l = i, r = j;
            if (i > 0 && ok(a[i - 1], a[i])) l = s[i - 1];
            if (j < n - 1 && ok(a[j], a[j + 1])) r = e[j + 1];
            res = r - l + 1;
        }
        swap(i, j);
        return res;
    }

    private void swap(int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    private boolean ok(int x, int y) {
        return Math.abs(x - y) <= 1;
    }
}
