import java.util.HashMap;
import java.util.Map;

// Weekly 532 Q2 (2026-12-12, zero AI). At index i, add digit sum of i - d into the counter, then count matches. O(n * 10).
public class CountPairsSameDigitSumFarApart {
    private void update(Map<Integer, Long> m, int k, long d) {
        long nv = m.getOrDefault(k, 0L) + d;
        if (nv <= 0) {
            m.remove(k);
        } else {
            m.put(k, nv);
        }
    }

    public long countPairs(int[] a, int d) {
        int n = a.length;
        int[] na = new int[n];
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            int sumdig = sumofdig(v);
            na[i] = sumdig;
        }
        Map<Integer, Long> cnt = new HashMap<>();
        long res = 0;
        for (int i = 0; i < n; ++i) {
            int head = i - d;
            if (head >= 0) {
                update(cnt, na[head], 1);
            }
            int cv = na[i];
            long pre = cnt.getOrDefault(cv, 0L);
            res += pre;
        }
        return res;
    }

    private int sumofdig(int v) {
        int res = 0;
        while (v > 0) {
            int d = v % 10;
            res += d;
            v /= 10;
        }
        return res;
    }
}
