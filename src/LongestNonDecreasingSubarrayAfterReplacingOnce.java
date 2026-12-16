// 3738. Longest Non-Decreasing Subarray After Replacing at most One Element
// For each replaced index i: left run ending at i-1, right run starting at i+1, join them if a[i-1] <= a[i+1]. O(n).
public class LongestNonDecreasingSubarrayAfterReplacingOnce {
    public int longestSubarray(int[] a) {
        int n = a.length;
        if (n == 1) {
            return 1;
        }
        int i = 0;
        int[] incstart = new int[n];
        int[] incend = new int[n];
        int res = 0;
        while (i < n) {
            int j = i + 1;
            while (j < n && a[j] >= a[j - 1]) {
                ++j;
            }
            int cur = j - i;
            res = Math.max(res, cur);
            for (int k = i; k < j; ++k) {
                incstart[k] = i;
                incend[k] = j - 1;
            }
            i = j;
        }
        for (i = 0; i < n; ++i) {
            int cur = 0;
            if (i < n - 1) {
                int clen = incend[i+1]-(i+1)+1;
                cur = Math.max(cur, clen+1);
            }
            if (i > 0) {
                int clen = i-1-incstart[i-1]+1;
                cur = Math.max(cur, clen+1);
            }
            if (i + 1 < n && i - 1 >= 0 && a[i + 1] >= a[i - 1]) {
                int clen1 = i-1-incstart[i-1]+1;
                int clen2 = incend[i+1]-(i+1)+1;
                cur = Math.max(cur, clen1+clen2 + 1);
            }
            res = Math.max(res, cur);
        }
        return res;
    }
}
