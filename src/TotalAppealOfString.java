import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TotalAppealOfString {
    // LC 2262, daily 2026-12-22.
    // Adding s[i] gives +1 to the substrings ending at i that start after the previous s[i]: i - pre of them.
    public long appealSum(String s) {
        char[] c = s.toCharArray();
        int n = c.length;
        long[] dp = new long[n + 1];
        // dp[i] is sum of distinct chars of all subarrays ending at i
        dp[0] = 0;
        int[] pre = new int[26];
        long res = 0;
        Arrays.fill(pre, -1);
        for (int i = 1; i <= n; ++i) {
            int realindex = i - 1;
            int cind = s.charAt(realindex) - 'a';
            int preindex = pre[cind];
            dp[i] = dp[i - 1] + (realindex - 1 - preindex) + 1;
            res += dp[i];
            pre[cind] = realindex;
        }
        return res;
    }
}

class TotalAppealOfStringFirstVersion {
    public long appealSum(String s) {
        int n = s.length();
        Map<Integer, Integer> m = new HashMap<>();

        long res = 0;
        long[] dp = new long[n];
        for (int i = 0; i < n; ++i) {
            int cind = s.charAt(i) - 'a';
            long cur = 0;
            if (!m.containsKey(cind)) {
                cur = (i == 0 ? 0 : dp[i - 1]) + (i + 1);
            } else {
                int pos = m.get(cind);
                long cur1 = dp[pos];
                long cur2 = dp[i - 1] - dp[pos] + (i - pos);
                cur = cur1 + cur2;
            }
            dp[i] = cur;
            m.put(cind, i);
            res += cur;
        }
        return res;
    }
}
