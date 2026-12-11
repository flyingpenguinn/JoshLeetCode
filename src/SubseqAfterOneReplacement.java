import java.util.Arrays;

// 3983. redo 2026-12-11: positions only, sentinels (left unmatched = tn, right unmatched = -1), no length arrays.
// replace at most one s[i]: greedy-match s[0..i-1] earliest (leftindex), s[i+1..] latest (rightindex),
// the replaced s[i] needs a free t position strictly between. next step: n+1 cut-point tables
// (L[0] = -1, R[sn] = tn) turn the i == 0 / i == sn-1 / sn == 1 branches into the single check L[i] < R[i+1] - 1.
public class SubseqAfterOneReplacement {
    public boolean canMakeSubsequence(String s, String t) {
        int sn = s.length();
        if (sn == 1) {
            return true;
        }
        int tn = t.length();
        char[] sc = s.toCharArray();
        char[] tc = t.toCharArray();
        int j = sn - 1;
        int[] rightindex = new int[sn];
        Arrays.fill(rightindex, -1);
        for (int i = tn - 1; i >= 0 && j >= 0; --i) {
            if (tc[i] == sc[j]) {
                rightindex[j] = i;
                --j;
            }
        }
        int[] leftindex = new int[sn];
        Arrays.fill(leftindex, tn);
        j = 0;
        for (int i = 0; i < tn && j < sn; ++i) {
            if (tc[i] == sc[j]) {
                leftindex[j] = i;
                ++j;
            }
        }
        for (int i = 0; i < sn; ++i) {
            if (i == 0) {
                if (rightindex[1] > 0) {
                    return true;
                }
            } else if (i == sn - 1) {
                if (leftindex[sn - 2] < tn - 1) {
                    return true;
                }
            } else {
                if (leftindex[i - 1] < rightindex[i + 1] - 1) {
                    return true;
                }
            }
        }
        return false;
    }
}
