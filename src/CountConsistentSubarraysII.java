import java.util.*;

public class CountConsistentSubarraysII {
    // LC 4114, Weekly 528 Q4, redo 2026-12-31 from scratch, 2 submissions (first one missed max(0, ...)).
    // Fix r: the l with AND(l..r) == v form one range [p, q], and there are at most ~31 such v.
    // AND <= min, so AND == min iff v itself appears in a[l..r], i.e. l <= last[v]: good l are p..min(q, last[v]).
    public long countConsistent(int[] a) {
        int n = a.length;
        Map<Integer, int[]> am = new HashMap<>();
        Map<Integer, Integer> last = new HashMap<>();
        long res = 0;
        for (int i = 0; i < n; ++i) {
            int v = a[i];
            Map<Integer, int[]> newam = new HashMap<>();
            for (int oldk : am.keySet()) {
                int newk = oldk & v;
                int oldstart1 = am.get(oldk)[0];
                int oldend1 = am.get(oldk)[1];
                if (newam.containsKey(newk)) {
                    int newstart1 = newam.get(newk)[0];
                    int newend1 = newam.get(newk)[1];
                    newam.get(newk)[0] = Math.min(oldstart1, newstart1);
                    newam.get(newk)[1] = Math.max(oldend1, newend1);
                } else {
                    newam.put(newk, new int[]{oldstart1, oldend1});
                }
            }
            if (newam.containsKey(v)) {
                newam.get(v)[1] = i;
            } else {
                newam.put(v, new int[]{i, i});
            }
            last.put(v, i);
            for (int key : newam.keySet()) {
                if (!last.containsKey(key)) {
                    continue;
                }
                int index = last.get(key);
                int p = newam.get(key)[0];
                int q = newam.get(key)[1];
                long counter = Math.max(0, Math.min(q, index) - p + 1);
                counter = Math.max(0, counter);
                res += counter;
            }
            am = newam;
        }
        return res;
    }
}
