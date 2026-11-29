// Weekly 530 Q2 (2026-11-28, virtual, zero AI): s[i] != s[i + k].
// The first k chars are free (26 each); every later char only has to avoid s[i - k] (25 each).
public class CountValidStringsKApart {
    public int countValidStrings(int n, int k) {
        long cur = 1;
        long mod = (long) 1e9 + 7;
        for (int i = 0; i < n; ++i) {
            if (i - k < 0) {
                cur *= 26;
            } else {
                cur *= 25;
            }
            cur %= mod;
        }
        return (int) cur;
    }
}
