import java.util.*;

public class MaxProfitFromTopoOrderVisitDag {
    // LC 3530. redo 2026-12-28: top down, direct prerequisites only, no graph needed
    // the sequence is the position 1..n: "who goes to the next position". st = who is already placed
    // trying every available node at each step walks through all topological orders
    private int[] dp;
    private int[] premask;

    public int maxProfit(int n, int[][] edges, int[] score) {
        premask = new int[n];
        for (int[] e : edges) {
            int v1 = e[0];
            int v2 = e[1];
            premask[v2] |= (1<<v1);
        }
        dp = new int[(1 << n)];
        Arrays.fill(dp, -1);
        return solve(0, score);
    }

    private int solve(int st, int[] sc){
        int n = sc.length;
        if(dp[st] != -1){
            return dp[st];
        }
        int index = Integer.bitCount(st)+1;
        int res = 0;
        for(int i=0; i<n; ++i){
            if(((st>>i)&1)==1){
                continue;
            }
            if( (premask[i] & st) == premask[i]){
                int nst = st|(1<<i);
                int later = index*sc[i] + solve(nst, sc);
                res = Math.max(res, later);
            }
        }
        dp[st] = res;
        return res;
    }
}

// 2025 version: bottom up, full dependency closure
class MaxProfitFromTopoOrderVisitDagBottomUp {
    // DAG problems usually neeed bitmask dp. 22 indicated this!
    // Dont really need a pos, use st to indicate which pos we are in
    private Map<Integer, Set<Integer>> g = new HashMap<>();
    private Map<Integer, Set<Integer>> dep = new HashMap<>();
    private int Min = (int) -1e9;
    private int[] dp;
    private int[] premask;

    public int maxProfit(int n, int[][] edges, int[] score) {
        for (int[] e : edges) {
            int v1 = e[0];
            int v2 = e[1];
            g.computeIfAbsent(v2, k -> new HashSet<>()).add(v1);
        }
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; ++i) {
            if (!seen[i]) {
                dfs(i, seen);
            }
        }
        premask = new int[n];
        for (int i = 0; i < n; ++i) {
            Set<Integer> alldep = dep.getOrDefault(i, new HashSet<>());
            for (int cdep : alldep) {
                premask[i] |= (1 << cdep);
            }
        }
        dp = new int[(1 << n)];
        Arrays.fill(dp, 0);
        for (int st = (1 << n) - 1; st >= 0; --st) {
            int pos = Integer.bitCount(st);
            int res = 0;
            for (int j = 0; j < n; ++j) {
                if (((st >> j) & 1) == 1) {
                    continue;
                }
                int prej = premask[j];
                if ((prej & st) == prej) {
                    int nst = st | (1 << j);
                    int later = (pos + 1) * score[j] + dp[nst];
                    res = Math.max(res, later);
                }
            }
            dp[st] = res;
        }
        return dp[0];
    }

    private void dfs(int i, boolean[] seen) {
        seen[i] = true;
        Set<Integer> alli = dep.getOrDefault(i, new HashSet<>());
        for (int ne : g.getOrDefault(i, new HashSet<>())) {
            if (!seen[ne]) {
                dfs(ne, seen);
            }
            Set<Integer> allne = dep.getOrDefault(ne, new HashSet<>());
            alli.addAll(allne);
            alli.add(ne);
        }
        dep.put(i, alli);
    }
}
