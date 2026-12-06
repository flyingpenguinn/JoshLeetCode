import base.TreeNode;

import java.util.ArrayDeque;
import java.util.Deque;

// LC 536. Redo 2026-12-05. Wrap the whole string in "( )"; the stack is the path from the root to the current node.
// '(' enters a new node, digits / '-' build the top node's value, ')' finishes the top node and hangs it
// under the new top (left first, then right).
public class ConstructBinaryTreeFromString {
    public TreeNode str2tree(String s) {
        if (s.isEmpty()) {
            return null;
        }
        s = "(" + s + ")";
        Deque<TreeNode> st = new ArrayDeque<>();
        int n = s.length();
        TreeNode last = null;
        int sign = 1;
        for (int i = 0; i < n; ++i) {
            char c = s.charAt(i);
            int cind = c - '0';
            if (c == '(') {
                st.push(new TreeNode(0));
                sign = 1;
            } else if (c == ')') {
                last = st.pop();
                if (!st.isEmpty()) {
                    if (st.peek().left == null) {
                        st.peek().left = last;
                    } else {
                        st.peek().right = last;
                    }
                }
                sign = 1;
            } else {
                int cv = st.peek().val;
                if (c == '-') {
                    sign = -1;
                } else {
                    int nv = cv * 10 + cind * sign;
                    st.peek().val = nv;
                }
            }
        }
        return last;
    }
}
