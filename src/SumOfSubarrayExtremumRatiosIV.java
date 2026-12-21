import java.util.*;

public class SumOfSubarrayExtremumRatiosIV {
    class SparseTable {
        int[][] sp;
        int[] lg;

        public SparseTable(int[] a) {
            int n = a.length;
            lg = new int[n + 1];
            for (int i = 2; i <= n; ++i) lg[i] = lg[i / 2] + 1;
            int K = lg[n] + 1;
            sp = new int[K][n];
            sp[0] = a.clone();
            for (int k = 1; k < K; ++k) {
                for (int i = 0; i + (1 << k) <= n; ++i) {
                    sp[k][i] = Math.max(sp[k - 1][i], sp[k - 1][i + (1 << (k - 1))]);
                }
            }
        }

        public int qmax(int l, int r) {
            int k = lg[r - l + 1];
            return Math.max(sp[k][l], sp[k][r - (1 << k) + 1]);
        }
    }

    public long extremumRatioSum(int[] a) {
        int n = a.length;
        Deque<Integer> st = new ArrayDeque<>();
        int[] left = new int[n];
        Arrays.fill(left, -1);
        int[] right = new int[n];
        Arrays.fill(right, n);
        int maxv = 0;
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            while (!st.isEmpty() && a[st.peek()] > v) {
                right[st.pop()] = i;
            }
            st.push(i);
            maxv = Math.max(maxv, v);
        }

        st.clear();
        for (int i = n - 1; i >= 0; --i) {
            int v = a[i];
            while (!st.isEmpty() && a[st.peek()] > v) {
                left[st.pop()] = i;
            }
            st.push(i);
        }
        long res = 0;
        SparseTable sp = new SparseTable(a);
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            long llen1 = i - left[i];
            long rlen1 = right[i] - i;
            long good1 = llen1 * rlen1;
            res += good1;
            for (int j = 2; j <= maxv / v; ++j) {
                int t = v * j - 1;
                int leftpos = binary1(a, i, t, sp);
                leftpos = Math.max(leftpos, left[i] + 1);
                int rightpos = binary2(a, i, t, sp);
                rightpos = Math.min(rightpos, right[i] - 1);
                long llen = i - leftpos + 1;
                int rlen = rightpos - i + 1;
                long small = llen * rlen;
                long all = (long) (right[i] - i) * (i -left[i]);
                long contri = all - small;
                res += contri;

            }
        }
        return res;
    }

    // left most that is <= t
    private int binary1(int[] a, int end, int t, SparseTable sp) {
        if (end < 0) {
            return end;
        }
        int l = 0;
        int u = end;
        while (l <= u) {
            int mid = l + (u - l) / 2;
            if (sp.qmax(mid, end) <= t) {
                u = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return l;
    }

    // right most that is <= t
    private int binary2(int[] a, int start, int t, SparseTable sp) {
        int n = a.length;
        if (start >= n) {
            return start;
        }
        int l = start;
        int u = n - 1;
        while (l <= u) {
            int mid = l + (u - l) / 2;
            if (sp.qmax(start, mid) <= t) {
                l = mid + 1;
            } else {
                u = mid - 1;
            }
        }
        return u;
    }
}

class SumOfSubarrayExtremumRatiosIVReference {
    int[][] sp;
    int[] lg;

    int qmax(int l, int r) {
        int k = lg[r - l + 1];
        return Math.max(sp[k][l], sp[k][r - (1 << k) + 1]);
    }

    public long extremumRatioSum(int[] a) {
        int n = a.length;

        // sparse table for range max
        lg = new int[n + 1];
        for (int i = 2; i <= n; ++i) lg[i] = lg[i / 2] + 1;
        int K = lg[n] + 1;
        sp = new int[K][n];
        sp[0] = a.clone();
        for (int k = 1; k < K; ++k)
            for (int i = 0; i + (1 << k) <= n; ++i)
                sp[k][i] = Math.max(sp[k - 1][i], sp[k - 1][i + (1 << (k - 1))]);

        // step 1: range where a[i] is the min (distinct values, no ties)
        int[] L = new int[n], R = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; ++i) {
            while (!st.isEmpty() && a[st.peek()] > a[i]) st.pop();
            L[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; --i) {
            while (!st.isEmpty() && a[st.peek()] > a[i]) st.pop();
            R[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }

        long res = 0;
        for (int i = 0; i < n; ++i) {
            long m = a[i];
            int lo = L[i] + 1, hi = R[i] - 1;
            long total = (long) (i - lo + 1) * (hi - i + 1);
            long big = qmax(lo, hi);

            // step 2: floor(mx/m) = #{k >= 1 : mx >= k*m}, sum over k
            // harmonic: k runs big/m <= V/a[i] times, distinct a[i]
            for (long k = 1; k * m <= big; ++k) {
                long T = k * m;

                // step 3: max < T  <=>  left part < T AND right part < T
                // leftmost bl in [lo, i] with max(a[bl..i]) < T
                int bl = i + 1;
                int p = lo, q = i;
                while (p <= q) {
                    int md = (p + q) / 2;
                    if (qmax(md, i) < T) { bl = md; q = md - 1; }
                    else p = md + 1;
                }
                // rightmost br in [i, hi] with max(a[i..br]) < T
                int br = i - 1;
                p = i; q = hi;
                while (p <= q) {
                    int md = (p + q) / 2;
                    if (qmax(i, md) < T) { br = md; p = md + 1; }
                    else q = md - 1;
                }
                long less = (bl > i) ? 0 : (long) (i - bl + 1) * (br - i + 1);

                // step 4: complement
                res += total - less;
            }
        }
        return res;
    }
}
