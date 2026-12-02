// 1201 Ugly Number III, redo 2026-12-02 (daily). Binary search on the answer + inclusion-exclusion count.
// 1 WA: int overflow in lcm. Note: lcm(a, lcm(b, c)) can still overflow long (a*b before dividing);
// safer: a / gcd(a, b) * b and cap at the search bound (answer <= 2e9, so u = 2e9 is enough).
public class UglyNumberIII {
    public int nthUglyNumber(int n, int a, int b, int c) {
        long l = Math.min(a, Math.min(b, c));
        long u = (long) 1e18;
        while (l <= u) {
            long mid = l + (u - l) / 2;
            if (count(mid, a, b, c) >= n) {
                u = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return (int) l;
    }

    private long count(long num, int a, int b, int c) {
        long v1 = num / a;
        long v2 = num / b;
        long v3 = num / c;
        long v4 = num / lcm(a, b);
        long v5 = num / lcm(b, c);
        long v6 = num / lcm(a, c);
        long v7 = num / (lcm(a, lcm(b, c)));
        return v1 + v2 + v3 - v4 - v5 - v6 + v7;
    }

    private long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private long lcm(long a, long b) {
        return a * b / gcd(a, b);
    }
}
