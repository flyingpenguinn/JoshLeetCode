import java.util.*;

// 1203 Sort Items by Groups Respecting Dependencies. Redo 2026-12-03 (daily, iPad, ~30 min, 1 WA).
// Two-level topo sort: give each -1 item its own group, topo-sort groups (edge only across groups),
// then topo-sort the items inside each group in group order. Cycle at either level -> empty array.
// WA: Set.of() is immutable; only put it after all edges are added (or use new HashSet<>()).
public class SortItemsByGroupRespectingDependencies {
    Map<Integer, Set<Integer>> g1 = new HashMap<>();
    Map<Integer, Set<Integer>> g2 = new HashMap<>();
    Map<Integer, Set<Integer>> rgm = new HashMap<>();

    private List<Integer> topo(Map<Integer, Set<Integer>> g) {
        Map<Integer, Integer> st = new HashMap<>();
        List<Integer> cur = new ArrayList<>();
        for (int k : g.keySet()) {
            if (st.getOrDefault(k, 0) == 0) {
                boolean bad = dfs(g, k, st, cur);
                if (bad) {
                    return null;
                }
            }
        }
        Collections.reverse(cur);
        return cur;
    }

    private boolean dfs(Map<Integer, Set<Integer>> g, int i, Map<Integer, Integer> st, List<Integer> l) {
        st.put(i, 1);
        for (int ne : g.getOrDefault(i, Set.of())) {
            int cst = st.getOrDefault(ne, 0);
            if (cst == 1) {
                return true;
            }
            if (cst == 0) {
                boolean later = dfs(g, ne, st, l);
                if (later) {
                    return true;
                }
            }
        }
        st.put(i, 2);
        l.add(i);
        return false;
    }

    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int fg = m + 1;
        for (int i = 0; i < n; ++i) {
            if (group[i] == -1) {
                group[i] = fg++;
            }
            rgm.computeIfAbsent(group[i], p -> new HashSet<>()).add(i);
        }
        for (int i = 0; i < beforeItems.size(); ++i) {
            List<Integer> bli = beforeItems.get(i);
            int gi = group[i];
            for (int bi : bli) {
                int gbi = group[bi];
                if (gbi != gi) {
                    g1.computeIfAbsent(gbi, p -> new HashSet<>()).add(gi);
                }
                g2.computeIfAbsent(bi, p -> new HashSet<>()).add(i);
            }
        }
        for (int i = 0; i < n; ++i) {
            if (!g1.containsKey(group[i])) {
                g1.put(group[i], Set.of());
            }
        }
        List<Integer> groups = topo(g1);
        if (groups == null) {
            return new int[0];
        }
        int[] res = new int[n];
        int ri = 0;
        for (int gi : groups) {
            Set<Integer> ig = rgm.get(gi);
            Map<Integer, Set<Integer>> cg = new HashMap<>();
            for (int key : ig) {
                Set<Integer> ek = g2.getOrDefault(key, Set.of());
                for (int eik : ek) {
                    if (ig.contains(eik)) {
                        cg.computeIfAbsent(key, p -> new HashSet<>()).add(eik);
                    }
                }
                if (!cg.containsKey(key)) {
                    cg.put(key, Set.of());
                }
            }
            List<Integer> nodes = topo(cg);
            if (nodes == null) {
                return new int[0];
            }
            for (int ni : nodes) {
                res[ri++] = ni;
            }
        }
        return res;
    }
}
