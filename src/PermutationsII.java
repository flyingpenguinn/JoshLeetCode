import java.util.*;

/*
LC#47
Given a collection of numbers that might contain duplicates, return all possible unique permutations.

Redo 2026-12-07 (after D21 C3 "fair numbers"): enumerate by VALUE with a count bag, not by index.
Each position tries each distinct value once, so equal values never produce duplicate permutations.
The bag is copied per call so keys can be removed without a ConcurrentModificationException
(alternative: iterate over a snapshot of the keys and restore counts in place).
Index-based alternative: sort, used[], skip if a[i] == a[i-1] && !used[i-1].
 */
public class PermutationsII {
    private List<List<Integer>> res = new ArrayList<>();

    public List<List<Integer>> permuteUnique(int[] a) {
        Map<Integer, Integer> m = new HashMap<>();
        for (int ai : a) {
            m.put(ai, m.getOrDefault(ai, 0) + 1);
        }
        List<Integer> cur = new ArrayList<>();
        int n = a.length;
        dfs(n, m, cur);
        return res;
    }

    private void dfs(int n, Map<Integer, Integer> m, List<Integer> cur) {
        if (cur.size() == n) {
            res.add(new ArrayList<>(cur));
            return;
        }
        for (int k : m.keySet()) {
            cur.add(k);
            int nv = m.get(k) - 1;
            Map<Integer, Integer> nm = new HashMap<>(m);
            if (nv > 0) {
                nm.put(k, nv);
            } else {
                nm.remove(k);
            }
            dfs(n, nm, cur);
            cur.remove(cur.size() - 1);
        }
    }
}
