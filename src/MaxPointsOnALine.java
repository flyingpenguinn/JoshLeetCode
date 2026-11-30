import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// LC#149. Redo 2026-11-30, one shot: fix point i, key = reduced slope (Fraction, x/0 -> 1/0), count, +1 for i.
// Fraction is the same as base/Fractions.Fraction, inlined so the file pastes into LeetCode as is.
public class MaxPointsOnALine {
    public static class Fraction implements Comparable<Fraction> {
        public final long a; // numerator
        public final long b; // denominator, always > 0 (or 0 for ±1/0)

        public Fraction(long a, long b) {
            if (a == 0 && b == 0) {
                throw new ArithmeticException("0/0");
            }
            if (b < 0 || (b == 0 && a < 0)) {
                a = -a;
                b = -b;
            }
            long g = gcd(Math.abs(a), b);
            this.a = a / g;
            this.b = b / g;
        }

        private static long gcd(long x, long y) {
            return y == 0 ? x : gcd(y, x % y);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Fraction f)) return false;
            return a == f.a && b == f.b;
        }

        @Override
        public int hashCode() {
            return Objects.hash(a, b);
        }

        @Override
        public String toString() {
            return a + "/" + b;
        }

        // assumes |a|, |b| <= ~3e9 so the cross products fit in long
        @Override
        public int compareTo(Fraction o) {
            return Long.compare(a * o.b, o.a * b);
        }
    }

    public int maxPoints(int[][] p) {
        int n = p.length;
        int res = 0;
        for (int i = 0; i < n; ++i) {
            int xi = p[i][0];
            int yi = p[i][1];
            Map<Fraction, Integer> m = new HashMap<>();
            for (int j = 0; j < n; ++j) {
                if (i == j) {
                    continue;
                }
                int xj = p[j][0];
                int yj = p[j][1];
                Fraction f = new Fraction(yj - yi, xj - xi);
                int nv = m.getOrDefault(f, 0) + 1;
                m.put(f, nv);
            }
            for (int v : m.values()) {
                res = Math.max(res, v);
            }
        }
        return res + 1;
    }
}
