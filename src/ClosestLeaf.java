import base.TreeNode;

import java.util.*;

// LC 742 Closest Leaf in a Binary Tree. Redo 2026-12-12 with rerooting (a BFS from k over parent links also works).
// dp[v] = {1 + distance to nearest leaf in v's subtree, that leaf}. dfs2 passes down the best leaf outside the child's
// subtree: via the parent's outside (+1 step) or via the sibling's subtree (+2 steps).
// First try missed the +1 on the parent's outside value (classic reroot slip); fixed, checked against BFS on random trees.
public class ClosestLeaf {
    private Map<TreeNode, int[]> dp = new HashMap<>();

    private int Max = (int) 1e9;

    public int findClosestLeaf(TreeNode root, int k) {
        if (root == null) {
            return 0;
        }
        dfs(root);
        dfs2(root, k, new int[]{Max, -1});
        return res;
    }

    private int res = Max;

    private void dfs2(TreeNode cur, int k, int[] other) {
        int[] curv = Arrays.copyOf(dp.get(cur), 2);
        if (other[0] < curv[0]) {
            curv = Arrays.copyOf(other, 2);
        }
        if (cur.val == k) {
            res = curv[1];
            return;
        }

        if (cur.left != null) {
            int[] newcurv = Arrays.copyOf(other, 2);
            newcurv[0] += 1;
            if (cur.right != null) {
                int[] newcurv2 = Arrays.copyOf(dp.get(cur.right), 2);
                newcurv2[0] += 2;
                if (newcurv[0] > newcurv2[0]) {
                    newcurv = newcurv2;
                }
            }
            dfs2(cur.left, k, newcurv);

        }
        if (cur.right != null) {
            int[] newcurv = Arrays.copyOf(other, 2);
            newcurv[0] += 1;
            if (cur.left != null) {
                int[] newcurv2 = Arrays.copyOf(dp.get(cur.left), 2);
                newcurv2[0] += 2;
                if (newcurv[0] > newcurv2[0]) {
                    newcurv = newcurv2;
                }
            }
            dfs2(cur.right, k, newcurv);
        }
    }


    private int[] dfs(TreeNode root) {
        if (root.left == null && root.right == null) {
            dp.put(root, new int[]{1, root.val});
            return new int[]{1, root.val};
        }
        int[] lc = new int[]{Max, -1};
        if (root.left != null) {
            lc = dfs(root.left);
        }
        int[] rc = new int[]{Max, -1};
        if (root.right != null) {
            rc = dfs(root.right);
        }
        int[] cc = Arrays.copyOf(lc, 2);
        if (lc[0] > rc[0]) {
            cc = Arrays.copyOf(rc, 2);
        }
        cc[0] += 1;
        dp.put(root, cc);
        return cc;
    }
}
