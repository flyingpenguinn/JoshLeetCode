import java.util.HashMap;
import java.util.Map;

// Weekly 531 Q3 (2026-12-05, zero AI, 1 WA: summed psize of non-roots). Function-graph family, "can merge" row:
// each mirrored pair (a[i], a[n-1-i]) must end up equal -> union them; a component of c values needs c - 1 renames.
// Answer = sum over components (size - 1) = #values involved - #components.
public class MinOperationsToMakeArrayPalindromic {
    static class UF {
        // you should not be using pa directly always find!
        private Map<Integer, Integer> pa = new HashMap<>();
        private Map<Integer, Integer> psize = new HashMap<>();

        public UF() {

        }

        public int find(int i) {
            if (pa.getOrDefault(i, -1) == -1) {
                return i;
            }
            int rt = find(pa.get(i));
            pa.put(i, rt);
            return rt;
        }

        public boolean union(int i, int j) {
            int ai = find(i);
            int aj = find(j);
            if (ai == aj) {
                return false;
            }
            int sizei = psize.getOrDefault(ai, 1);
            int sizej = psize.getOrDefault(aj, 1);
            if (sizei < sizej) {
                pa.put(ai, aj);
                psize.put(aj, sizej + sizei);
            } else {
                pa.put(aj, ai);
                psize.put(ai, sizej + sizei);
            }
            return true;
        }
    }

    public int minOperations(int[] a) {
        int n = a.length;
        int i = 0;
        int j = n - 1;
        UF uf = new UF();
        while (i < j) {
            if (a[i] != a[j]) {
                uf.union(a[i], a[j]);
            }
            ++i;
            --j;
        }
        int res = 0;
        for (int key : uf.psize.keySet()) {
            if (uf.pa.getOrDefault(key, -1) != -1) {
                continue;
            }
            int csize = uf.psize.get(key);
            int other = csize - 1;
            res += other;
        }
        return res;
    }
}
