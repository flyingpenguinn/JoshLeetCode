import java.util.Arrays;
import java.util.TreeSet;

// Weekly 532 Q4 (2026-12-12, zero AI). Cache by letter pair (<= 351 pairs); per pair, count all, then sweep
// updating left/right distinct counts in O(1) per char. ~7e7 ops total.
// Post-contest (2026-12-12): BalancedSplitsInLetterRangeEvents below, Josh's rewrite (18 ms vs 100 ms).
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

// Post-contest rewrite (2026-12-12, Josh), 18 ms. lc only changes at a letter's first occurrence and rc only at its
// last occurrence, so lc - rc is constant between those points: check only first[k] / last[k] (<= 52 per pair),
// O(n + 26^2 * 52 * 26). lc - rc goes up at every distinct event point, so at most one point has lc == rc
// (that is why no break is needed).
class BalancedSplitsInLetterRangeEvents {
    private int UNDONE = -100;

    public int[] balancedSplits(String s, String[] qs) {
        char[] c = s.toCharArray();
        int[][] seen = new int[26][26];
        for (int i = 0; i < 26; ++i) {
            Arrays.fill(seen[i], UNDONE);
        }
        int n = c.length;
        int[] first = new int[26];
        Arrays.fill(first, -1);
        int[] last = new int[26];
        Arrays.fill(last, -1);
        for (int i = 0; i < n; ++i) {
            int cind = c[i] - 'a';
            if (first[cind] == -1) {
                first[cind] = i;
            }
            last[cind] = i;
        }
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
            res[qi] = -1;
            TreeSet<Integer> checks = new TreeSet<>();
            for (int k = cind1; k <= cind2; ++k) {
                if (first[k] < 0) {
                    continue;
                }
                checks.add(first[k]);
                checks.add(last[k]);
            }
            if (checks.isEmpty()) {
                res[qi] = 0;
                continue;
            }
            for (int ci : checks) {
                int lc = 0;
                int rc = 0;
                for (int i = 0; i < 26; ++i) {
                    if (i < cind1 || i > cind2) {
                        continue;
                    }
                    if (first[i] < 0) {
                        continue;
                    }
                    if (first[i] <= ci) {
                        ++lc;
                    }
                    if (last[i] > ci) {
                        ++rc;
                    }
                }
                if (lc == rc) {
                    res[qi] = ci;
                }
            }
            seen[cind1][cind2] = res[qi];
        }
        return res;
    }
}
