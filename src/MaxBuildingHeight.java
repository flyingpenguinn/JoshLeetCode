import java.util.Arrays;

// 1840. Redo 2026-12-24 (Josh), no hints. Add sentinels (1, 0) and (n, n - 1), so there are no special end segments.
// Two scans give each point its true cap, then the peak between neighbors is (a + b + d) / 2.
public class MaxBuildingHeight {
    public int maxBuilding(int n, int[][] r) {
        int rn = r.length;
        int[][] nr = new int[rn + 2][2];
        for (int i = 0; i < rn; ++i) {
            nr[i][0] = r[i][0];
            nr[i][1] = r[i][1];
        }
        int Max = n - 1;
        nr[rn][0] = 1;
        nr[rn][1] = 0;
        nr[rn + 1][0] = n;
        nr[rn + 1][1] = Max;
        Arrays.sort(nr, (x, y) -> Integer.compare(x[0], y[0]));
        rn += 2;
        long[] left = new long[rn];
        for (int i = 0; i < rn; ++i) {
            int dist = nr[i][0] - (i == 0 ? 0 : nr[i - 1][0]);
            long cleft = ((i == 0) ? 0 : left[i - 1]) + dist;
            long cur = Math.min(cleft, nr[i][1]);
            left[i] = cur;
        }
        long[] right = new long[rn];
        for (int i = rn - 1; i >= 0; --i) {
            int dist = (i == rn - 1 ? n + 1 : nr[i + 1][0]) - nr[i][0];
            long cright = ((i == rn - 1) ? Max : right[i + 1]) + dist;
            long cur = Math.min(left[i], cright);
            right[i] = cur;
        }
        long res = 0;
        for (int i = 1; i < rn; ++i) {
            long before = right[i - 1];
            long cur = right[i];
            long dist = nr[i][0] - nr[i - 1][0];
            long maxmiddle = (before + cur + dist) / 2;
            res = Math.max(res, maxmiddle);
        }
        return (int) res;
    }
}

// 1840. Maximum Building Height. Redo 2026-12-17 (Josh).
// Sort restrictions; left-to-right then right-to-left scans on restriction points only give each point its true cap.
// Between adjacent points (i, a) and (j, b) with d = j - i: x <= a + p and x <= b + (d - p), add them -> peak
// floor((a + b + d) / 2) (|a - b| <= d after the scans). Building 1 (height 0) starts the first segment; the last
// point climbs freely to n. O(r log r). Bugs fixed on the way: missing first segment, rn vs n, right scan start at
// rn + 1 (must be n + 1), int overflow in a + b + d.
class MaxBuildingHeight20261217 {

    public int maxBuilding(int n, int[][] rests) {
        int rn = rests.length;
        if (rn == 0) {
            return n - 1;
        }
        Arrays.sort(rests, (x, y) -> Integer.compare(x[0], y[0]));

        int lastindex = 1;
        int lasth = 0;
        int res = 0;
        int[] a = new int[rn];
        for (int i = 0; i < rn; ++i) {
            int index = rests[i][0];
            int capht = rests[i][1];
            int diff = index - lastindex;
            int maxpossible = lasth + diff;
            a[i] = Math.min(maxpossible, capht);
            lasth = a[i];
            lastindex = index;
        }
        int Max = (int) 1e9 + 10;
        lastindex = n + 1;
        lasth = Max;
        for (int i = rn - 1; i >= 0; --i) {
            int index = rests[i][0];
            int capht = rests[i][1];
            int diff = lastindex - index;
            int maxpossible = lasth + diff;

            int ccur = Math.min(maxpossible, capht);
            a[i] = Math.min(a[i], ccur);
            lasth = ccur;
            lastindex = index;
        }
        for (int i = 0; i < rn; ++i) {
            int diff = rests[i][0] - (i == 0 ? 1 : rests[i - 1][0]);
            long ccur = (0L + (i == 0 ? 0 : a[i - 1]) + a[i] + diff) / 2;
            res = Math.max(res, (int) ccur);
        }
        int lastrest = rests[rn - 1][0];
        int lastbh = (n - lastrest) + a[rn - 1];
        res = Math.max(res, lastbh);
        return res;
    }
}

// 2021 version (two scans + binary search for the peak between restrictions).
class MaxBuildingHeightOld {
    // scan twice: left-> right and right-> left for the appropriate max height for each i
    // then do binary for good number in between
    // scan left to right then right to left for the height restrictions between adjacent buildings.
    // then do a 3rd scan for the max height between buildings
    public int maxBuilding(int n, int[][] rs) {
        int rn = rs.length;
        if (rn == 0) {
            return n - 1;
        }
        Arrays.sort(rs, (x, y) -> Integer.compare(x[0], y[0]));
        for (int i = 0; i < rn; i++) {
            int index = rs[i][0];
            rs[i][1] = Math.min(index - 1, rs[i][1]);
            // index -1 is what we can get the most
            if (i > 0) {
                // from the left we can get left height + the diff
                int maxv = rs[i - 1][1] + (index - rs[i - 1][0]);
                rs[i][1] = Math.min(rs[i][1], maxv);
            }
        }
        int res = n - rs[rn - 1][0] + rs[rn - 1][1];
        for (int i = rn - 2; i >= 0; i--) {
            int index = rs[i][0];
            // from the right same story
            int maxv = rs[i + 1][1] + (rs[i + 1][0] - index);
            rs[i][1] = Math.min(rs[i][1], maxv);
        }
        // x-small+1 + x-big = diff+1 => x = diff + small +big
        for (int i = 0; i < rn; i++) {
            res = Math.max(res, rs[i][1]);
            if (i > 0) {
                int mid = (rs[i][1] + rs[i - 1][1] + (rs[i][0] - rs[i - 1][0])) / 2;
                res = Math.max(res, mid);
            }
        }
        return res;
    }

}
