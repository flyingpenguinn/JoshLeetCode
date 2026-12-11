import java.util.Arrays;

// 3983. daily 2026-12-10, AC after 4 WA (no match indices at first, missing the "gap >= 1" check, sn == 1 edge).
// replace at most one s[i]: greedy-match s[0..i-1] as early as possible (left), s[i+1..] as late as possible (right),
// then the replaced s[i] needs at least one free t position strictly between them. "0 replacements" is covered:
// if s is already a subsequence, i = 0 works since s[1]'s latest match is after s[0]'s match.
public class MakeSubsequenceWithOneReplacement {
    public boolean canMakeSubsequence(String s, String t) {
        int sn = s.length();
        if (sn == 1) {
            return true;
        }
        int tn = t.length();
        char[] sc = s.toCharArray();
        char[] tc = t.toCharArray();
        int j = sn - 1;
        int[] right = new int[sn];
        int[] rightindex = new int[sn];
        Arrays.fill(right, -1);
        int len = 0;
        for (int i = tn - 1; i >= 0 && j >= 0; --i) {
            if (tc[i] == sc[j]) {
                right[j] = ++len;
                rightindex[j] = i;
                --j;
            }
        }
        int[] left = new int[sn];
        int[] leftindex = new int[sn];
        Arrays.fill(left, -1);
        j = 0;
        len = 0;
        for (int i = 0; i < tn && j < sn; ++i) {
            if (tc[i] == sc[j]) {
                left[j] = ++len;
                leftindex[j] = i;
                ++j;
            }
        }
        for (int i = 0; i < sn; ++i) {
            if (i == 0) {
                if (right[1] == sn - 1 && rightindex[1] != 0) {
                    return true;
                }
            } else if (i == sn - 1) {
                if (left[sn - 2] == sn - 1 && leftindex[sn - 2] != tn - 1) {
                    return true;
                }
            } else {
                if (left[i - 1] + right[i + 1] == sn - 1 && leftindex[i - 1] < rightindex[i + 1] - 1) {
                    return true;
                }
            }
        }
        return false;
    }
}
