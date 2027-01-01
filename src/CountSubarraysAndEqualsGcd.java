import java.util.*;

public class CountSubarraysAndEqualsGcd {
    // LC 4155, Weekly 534 Q3. redo 2027-01-01, no hints, same skeleton as 4156.
    // Fix r: every (and, gcd) pair owns one range [p, q] of left ends. Pairs with and == gcd add q - p + 1.
    class Key {
        final long andv;
        final long gcdv;

        public Key(long andv, long gcdv) {
            this.andv = andv;
            this.gcdv = gcdv;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Key key = (Key) o;
            return andv == key.andv && gcdv == key.gcdv;
        }

        @Override
        public int hashCode() {
            return Objects.hash(andv, gcdv);
        }
    }

    private long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public long countSubarrays(int[] a) {
        int n = a.length;
        Map<Key, int[]> am = new HashMap<>();

        long res = 0;
        for (int i = 0; i < n; ++i) {
            long v = a[i];
            Map<Key, int[]> newam = new HashMap<>();
            for (Key oldk : am.keySet()) {
                long newAnd = oldk.andv & v;
                long newgcd = gcd(oldk.gcdv, v);
                int oldstart1 = am.get(oldk)[0];
                int oldend1 = am.get(oldk)[1];
                Key newk = new Key(newAnd, newgcd);
                if (newam.containsKey(newk)) {
                    int newstart1 = newam.get(newk)[0];
                    int newend1 = newam.get(newk)[1];
                    newam.get(newk)[0] = Math.min(oldstart1, newstart1);
                    newam.get(newk)[1] = Math.max(oldend1, newend1);
                } else {
                    newam.put(newk, new int[]{oldstart1, oldend1});
                }
            }
            Key ck = new Key(v, v);
            if (newam.containsKey(ck)) {
                newam.get(ck)[1] = i;
            } else {
                newam.put(ck, new int[]{i, i});
            }
            for (Key newk : newam.keySet()) {
                if (newk.andv == newk.gcdv) {
                    int cstart = newam.get(newk)[0];
                    int cend = newam.get(newk)[1];
                    res += cend - cstart + 1;
                }
            }
            am = newam;
        }
        return res;
    }
}
