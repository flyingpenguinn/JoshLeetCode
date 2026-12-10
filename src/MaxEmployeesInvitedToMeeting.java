import java.util.*;

// 2127. redo 2026-12-10 (iPad, ~20 min, 3 WA: 2 on the dfs cycle length, 1 on taking max instead of summing 2-cycles).
// shapes: a cycle of length > 2 sits alone; every 2-cycle u<->v plus the longest chain into u and into v
// forms a line, and all such lines can share one table -> answer = max(longest big cycle, sum of 2-cycle lines).
// dfs (colors + position on the current path) for cycle lengths; Kahn peeling for the longest chain into each node.
public class MaxEmployeesInvitedToMeeting {
    private int maxcycle = 0;

    public int maximumInvitations(int[] f) {
        int n = f.length;
        int[] st = new int[n];
        int[] ind = new int[n];
        int[] seq = new int[n];
        for (int i = 0; i < n; ++i) {
            if (st[i] == 0) {
                dfs(f, i, st, 0, seq);
            }
            int ne = f[i];
            ++ind[ne];
        }
        int[] dep = new int[n];
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; ++i) {
            if (ind[i] == 0) {
                q.offerLast(i);
                dep[i] = 0;
            }
        }
        while (!q.isEmpty()) {
            int top = q.pollFirst();
            int ne = f[top];
            dep[ne] = Math.max(dep[ne], dep[top] + 1);
            --ind[ne];
            if (ind[ne] == 0) {
                q.offerLast(ne);
            }
        }
        int res = maxcycle;
        int twos = 0;
        for (int i = 0; i < n; ++i) {
            int ne = f[i];
            if (i < ne && f[ne] == i) {
                int v1 = dep[ne];
                int v2 = dep[i];
                int cur = v1 + v2 + 2;
                twos += cur;
            }
        }
        res = Math.max(res, twos);
        return res;
    }

    private void dfs(int[] f, int i, int[] st, int cseq, int[] seq) {
        st[i] = 1;
        int ne = f[i];
        ++cseq;
        seq[i] = cseq;
        if (st[ne] == 1) {
            maxcycle = Math.max(maxcycle, cseq - seq[ne] + 1);
        } else if (st[ne] == 0) {
            dfs(f, ne, st, cseq, seq);
        }
        st[i] = 2;
    }
}
