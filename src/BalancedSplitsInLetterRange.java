import java.util.Arrays;

// Weekly 532 Q4 (2026-12-12, zero AI). Cache by letter pair (<= 351 pairs); per pair, count all, then sweep
// updating left/right distinct counts in O(1) per char. ~7e7 ops total.
// Post-contest idea: counts only change at each letter's first / last occurrence -> <= 52 events per pair.
public class BalancedSplitsInLetterRange {
    private int UNDONE = -100;

    public int[] balancedSplits(String s, String[] qs) {
        char[] c = s.toCharArray();
        int[][] seen = new int[26][26];
        for (int i = 0; i < 26; ++i) {
            Arrays.fill(seen[i], UNDONE);
        }
        int n = c.length;
        int qn = qs.length;
        int[] res = new int[qn];
        for (int qi = 0; qi < qn; ++qi) {
            char cv1 = qs[qi].charAt(0);
            char cv2 = qs[qi].charAt(1);
            int cind1 = cv1 - 'a';
            int cind2 = cv2 - 'a';
            if (seen[cind1][cind2] != UNDONE) {
                res[qi] = seen[cind1][cind2];
                continue;
            }
            int[] all = new int[26];
            for (int j = 0; j < n; ++j) {
                int cind = c[j] - 'a';
                if (cind < cind1 || cind > cind2) {
                    continue;
                }
                ++all[cind];
            }
            int rc = 0;
            for (int k = 0; k < 26; ++k) {
                if (all[k] > 0) {
                    ++rc;
                }
            }
            int lc = 0;
            int[] left = new int[26];
            res[qi] = -1;
            boolean nonempty = false;
            for (int j = 0; j < n; ++j) {
                int cind = c[j] - 'a';
                if (cind < cind1 || cind > cind2) {
                    continue;
                }
                nonempty = true;
                if (left[cind] == 0) {
                    ++lc;
                }
                ++left[cind];
                --all[cind];
                if (all[cind] == 0) {
                    --rc;
                }
                if (lc == rc) {
                    res[qi] = j;
                    break;
                }
            }
            if (!nonempty) {
                res[qi] = 0;
            }
            seen[cind1][cind2] = res[qi];
        }
        return res;
    }
}
