// 878 Nth Magical Number, redo 2026-12-02. Two-number version of 1201:
// binary search on the answer, count = x/a + x/b - x/lcm(a, b).
public class NthMagicNumber {
    public int nthMagicalNumber(int n, int a, int b) {
        long l = Math.min(a, b);
        long u = (long) 2e18;
        while (l <= u) {
            long mid = l + (u - l) / 2;
            long v1 = mid / a;
            long v2 = mid / b;
            long v3 = mid / (lcm(a, b));
            long cnt = v1 + v2 - v3;
            if (cnt >= n) {
                u = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return (int) (l % ((long) 1e9 + 7));
    }

    private long lcm(long a, long b) {
        return a * b / gcd(a, b);
    }

    private long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }
}
