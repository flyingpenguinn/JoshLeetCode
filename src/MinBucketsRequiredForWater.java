// 2086. Daily 2026-12-06: first solved with a 2-state DP (left neighbor has a bucket?), then this greedy.
// Scan left to right; for each H not yet fed: put the bucket on the right if possible, else on the left, else -1.
// Proof (exchange): keep an optimal solution containing all greedy buckets so far. If it feeds H_i from i-1,
// that bucket feeds only H_i (an H at i-2 was already fed by greedy from i-3), so move it to i+1: same size, still valid.
public class MinBucketsRequiredForWater {
    public int minimumBuckets(String h) {
        char[] c = h.toCharArray();
        int n = c.length;
        int res = 0;
        for (int i = 0; i < n; ++i) {
            if (c[i] == 'H') {
                if (i - 1 >= 0 && c[i - 1] == 'F') {
                    continue;
                } else if (i + 1 < n && c[i + 1] == '.') {
                    ++res;
                    c[i + 1] = 'F';
                } else if (i - 1 >= 0 && c[i - 1] == '.') {
                    ++res;
                    c[i - 1] = 'F';
                } else {
                    return -1;
                }
            }
        }
        return res;
    }
}
