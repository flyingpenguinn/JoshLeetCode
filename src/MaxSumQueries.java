import java.util.*;

// 2736. Maximum Sum Queries
// 2026-12-16 (Josh): first own solve. Offline. Points sorted by nums1 desc, queries by x desc; insert points with nums1 >= x into a
// max BIT indexed by reversed rank of nums2 (larger nums2 -> smaller index), so "nums2 >= y" becomes a prefix max.
// O((n + q) log n). nums1 + nums2 <= 2e9 still fits in int.
public class MaxSumQueries {
    private int[] bit;

    private int q(int i) {
        int res = -1;
        while (i > 0) {
            res = Math.max(res, bit[i]);
            i -= i & (-i);
        }
        return res;
    }

    private void u(int i, int v) {
        while (i < bit.length) {
            bit[i] = Math.max(bit[i], v);
            i += i & (-i);
        }
    }

    public int[] maximumSumQueries(int[] a, int[] b, int[][] qs) {
        int n = a.length;
        int qn = qs.length;
        int[][] nqs = new int[qn][3];

        for (int i = 0; i < qn; ++i) {
            nqs[i][0] = qs[i][0];
            nqs[i][1] = qs[i][1];
            nqs[i][2] = i;
        }
        int[] sb = Arrays.copyOf(b, n);
        Arrays.sort(sb);
        int rank = 1;
        TreeMap<Integer, Integer> rm = new TreeMap<>();
        for (int i = 0; i < n; ++i) {
            if (i == 0 || sb[i] != sb[i - 1]) {
                rm.put(sb[i], rank++);
            }
        }
        TreeMap<Integer, Integer> revm = new TreeMap<>();
        for (int key : rm.keySet()) {
            int raw = rm.get(key);
            int revrank = rank - raw;
            revm.put(key, revrank);
        }
        Arrays.sort(nqs, (x, y) -> Integer.compare(y[0], x[0]));
        bit = new int[rank + 1];
        Arrays.fill(bit, -1);
        int j = 0;
        int[] res = new int[qn];
        int[][] sa = new int[n][3];
        for (int i = 0; i < n; ++i) {
            sa[i][0] = a[i];
            sa[i][1] = b[i];
            sa[i][2] = a[i] + b[i];
        }
        Arrays.sort(sa, (x, y) -> Integer.compare(y[0], x[0]));
        for (int i = 0; i < qn; ++i) {
            while (j < n && sa[j][0] >= nqs[i][0]) {
                int jrank = revm.get(sa[j][1]);
                int jrankv = sa[j][2];
                u(jrank, jrankv);
                ++j;
            }
            int cv = -1;
            Integer lookup1 = rm.ceilingKey(nqs[i][1]);
            if (lookup1 != null) {
                int rrank = rank - rm.get(lookup1);
                cv = q(rrank);
            }
            int index = nqs[i][2];
            res[index] = cv;
        }
        return res;
    }
}

// 2023 version, not Josh's own code (reference copied at the time): same offline sweep, but a TreeMap staircase (keep only (y, sum) not dominated by a larger y with a larger sum)
// instead of a BIT.
class MaxSumQueriesStaircase {

    public int[] maximumSumQueries(int[] nums1, int[] nums2, int[][] queries) {
        int n = nums1.length;
        int[][] arr = new int[n][2];
        for (int i = 0; i < n; i++) {
            arr[i][0] = nums1[i];
            arr[i][1] = nums2[i];
        }
        Arrays.sort(arr, (a, b) -> Integer.compare(b[0], a[0]));
        int qn = queries.length;
        int[][] qs = new int[qn][3];

        for(int i = 0; i< qn; ++i){
            qs[i][0] = queries[i][0];
            qs[i][1] = queries[i][1];
            qs[i][2] = i;
        }
        Arrays.sort(qs, (a, b) -> Integer.compare(b[0], a[0]));

        TreeMap<Integer, Integer> ysum = new TreeMap<>();
        int p = 0;
        int[] res = new int[qn]; // p for arr
        Arrays.fill(res, -1);
        for (int i = 0; i < qn; i++) {
            int[] q = qs[i];

            // Only add pair that x >= q[0]
            while (p < n && arr[p][0] >= q[0]) {
                int x = arr[p][0];
                int y = arr[p][1];
                int sum = x + y;
                update(ysum, y, sum);
                ++p;
            }

            // query
            // All Xs are good, find proper y.
            Integer key = ysum.ceilingKey(q[1]);
            if (key == null) {
                // no >= y
                continue;
            }
            int cur = ysum.get(key);
            res[q[2]] = cur;
        }
        return res;
    }

    // remove all entry that y is smaller and sum is less
    private void update(TreeMap<Integer, Integer> ysum, int y, int sum) {
        Integer key = ysum.ceilingKey(y);

        // Check if a y' that y' >= y has bigger value.
        // do not insert if current answer is good enough
        if (key != null && ysum.get(key) >= sum) {
            return;
        }

        key = ysum.floorKey(y);
        while (key != null && ysum.get(key) <= sum) {
            ysum.remove(key);
            key = ysum.floorKey(y); // find next key
        }

        ysum.put(y, sum);
    }
}
