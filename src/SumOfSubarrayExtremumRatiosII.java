import java.util.*;
public class SumOfSubarrayExtremumRatiosII {
    static class Node {
        int l, r;
        double sum;

        Node(int l, int r, double sum) {
            this.l = l;
            this.r = r;
            this.sum = sum;
        }

    }

    static class SegTree {
        Node[] tree;
        double[] lazy;
        int n;

        SegTree(int n) {
            this.n = n;
            this.tree = new Node[4 * n + 5];
            this.lazy = new double[4 * n + 5];
            Arrays.fill(this.lazy, 1.0);
            build(1, 0, n - 1);
        }

        private void build(int idx, int l, int r) {
            if (l == r) {
                tree[idx] = new Node(l, r, 0.0);
                return;
            }

            int mid = l + (r - l) / 2;
            build(idx * 2, l, mid);
            build(idx * 2 + 1, mid + 1, r);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private Node merge(Node left, Node right) {
            return new Node(
                    left.l,
                    right.r,
                    left.sum + right.sum
            );
        }

        private void applyMulti(int idx, double mv) {
            Node cur = tree[idx];
            cur.sum *= mv;
            lazy[idx] *= mv;
        }

        private void applyInit(int idx, double v) {
            Node cur = tree[idx];
            cur.sum = v;
            lazy[idx] = 1.0;
        }

        private double EPS = 1e-8;

        private void push(int idx) {
            if (Math.abs(lazy[idx] - 1.0) <= EPS) {
                return;
            }

            double delta = lazy[idx];

            applyMulti(idx * 2, delta);
            applyMulti(idx * 2 + 1, delta);

            lazy[idx] = 1.0;
        }


        public void rangeMulti(int ql, int qr, double delta) {
            rangeMulti(1, ql, qr, delta);
        }

        private void rangeMulti(int idx, int ql, int qr, double delta) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return;
            }

            if (ql <= cur.l && cur.r <= qr) {
                applyMulti(idx, delta);
                return;
            }

            push(idx);

            rangeMulti(idx * 2, ql, qr, delta);
            rangeMulti(idx * 2 + 1, ql, qr, delta);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        public Node query(int ql, int qr) {
            return query(1, ql, qr);
        }

        private Node query(int idx, int ql, int qr) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return null;
            }

            if (ql <= cur.l && cur.r <= qr) {
                return cur;
            }

            push(idx);

            Node left = query(idx * 2, ql, qr);
            Node right = query(idx * 2 + 1, ql, qr);

            if (left == null) {
                return right;
            }
            if (right == null) {
                return left;
            }
            return merge(left, right);
        }

        public void set(int pos, double v) {
            set(1, pos, pos, v);
        }

        private void set(int idx, int ql, int qr, double v) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return;
            }

            if (ql <= cur.l && cur.r <= qr) {
                applyInit(idx, v);
                return;
            }

            push(idx);

            set(idx * 2, ql, qr, v);
            set(idx * 2 + 1, ql, qr, v);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }
    }

    public double extremumRatioSum(int[] a) {
        int n = a.length;
        Deque<Integer> st1 = new ArrayDeque<>();
        Deque<Integer> st2 = new ArrayDeque<>();
        SegTree seg = new SegTree(n);
        double res = 0;
        for (int i = 0; i < n; ++i) {
            while (!st1.isEmpty() && a[st1.peek()] > a[i]) {
                int prev = st1.pop();
                int onebefore = st1.isEmpty() ? -1 : st1.peek();
                seg.rangeMulti(onebefore + 1, prev, 1.0 * a[prev] / a[i]);
            }
            while (!st2.isEmpty() && a[st2.peek()] < a[i]) {
                int prev = st2.pop();
                int onebefore = st2.isEmpty() ? -1 : st2.peek();
                seg.rangeMulti(onebefore + 1, prev, 1.0 * a[i] / a[prev]);
            }
            seg.set(i, 1);
            st1.push(i);
            st2.push(i);
            double cadd = seg.query(0, n-1).sum;
            res += cadd;
        }
        return res;
    }
}

class SumOfSubarrayExtremumRatiosIIReference {
    static class Node {
        int l, r;
        double sum;

        Node(int l, int r, double sum) {
            this.l = l;
            this.r = r;
            this.sum = sum;
        }

        int len() {
            return r - l + 1;
        }
    }

    static class SegTree {
        Node[] tree;
        double[] lazy;
        int n;

        SegTree(int n) {
            this.n = n;
            this.tree = new Node[4 * n + 5];
            this.lazy = new double[4 * n + 5];
            build(1, 0, n - 1);
        }

        // FIX 1: build all nodes first, leaves start at 0, lazy starts at 1
        private void build(int idx, int l, int r) {
            lazy[idx] = 1;
            if (l == r) {
                tree[idx] = new Node(l, r, 0);
                return;
            }
            int m = (l + r) / 2;
            build(idx * 2, l, m);
            build(idx * 2 + 1, m + 1, r);
            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private Node merge(Node left, Node right) {
            return new Node(
                    left.l,
                    right.r,
                    left.sum + right.sum
            );
        }

        private void applyValueMulti(int idx, double delta) {
            Node cur = tree[idx];
            cur.sum *= delta;
            lazy[idx] *= delta;
        }

        // FIX 2: identity of multiplication is 1, not 0
        private void push(int idx) {
            if (lazy[idx] == 1) {
                return;
            }

            double delta = lazy[idx];

            applyValueMulti(idx * 2, delta);
            applyValueMulti(idx * 2 + 1, delta);

            lazy[idx] = 1;
        }

        public void rangeMulti(int ql, int qr, double v) {
            rangeMulti(1, ql, qr, v);
        }

        void insert(int idx, int ql, int qr, int i) {
            if (ql == qr) {
                tree[idx] = new Node(ql, qr, 1);
                return;
            }
            push(idx);
            int m = (ql + qr) / 2;
            if (i <= m) {
                insert(2 * idx, ql, m, i);
            } else {
                insert(2 * idx + 1, m + 1, qr, i);
            }
            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private void rangeMulti(int idx, int ql, int qr, double v) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return;
            }

            if (ql <= cur.l && cur.r <= qr) {
                applyValueMulti(idx, v);
                return;
            }

            push(idx);

            rangeMulti(idx * 2, ql, qr, v);
            rangeMulti(idx * 2 + 1, ql, qr, v);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        public Node query(int ql, int qr) {
            return query(1, ql, qr);
        }

        private Node query(int idx, int ql, int qr) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return null;
            }

            if (ql <= cur.l && cur.r <= qr) {
                return cur;
            }

            push(idx);

            Node left = query(idx * 2, ql, qr);
            Node right = query(idx * 2 + 1, ql, qr);

            if (left == null) {
                return right;
            }
            if (right == null) {
                return left;
            }
            return merge(left, right);
        }
    }

    public double extremumRatioSum(int[] a) {
        int n = a.length;
        SegTree seg = new SegTree(n);
        Deque<Integer> lv = new ArrayDeque<>();
        Deque<Integer> hv = new ArrayDeque<>();
        double res = 0;
        for (int i = 0; i < n; ++i) {
            double x = a[i];
            while (!lv.isEmpty() && a[lv.peek()] > x) {
                int j = lv.pop();
                int left = lv.isEmpty() ? 0 : lv.peek() + 1;
                seg.rangeMulti(left, j, a[j] / x);
            }
            while (!hv.isEmpty() && a[hv.peek()] < x) {
                int j = hv.pop();
                int left = hv.isEmpty() ? 0 : hv.peek() + 1;
                seg.rangeMulti(left, j, x / a[j]);
            }
            lv.push(i);
            hv.push(i);
            seg.insert(1, 0, n - 1, i);
            res += seg.query(0, n - 1).sum;
        }
        return res;
    }
}
