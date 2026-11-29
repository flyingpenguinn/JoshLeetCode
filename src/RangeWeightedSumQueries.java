import java.util.ArrayList;
import java.util.List;

// Weekly 530 Q4 (2026-11-28, virtual, zero AI, ~14 min). Point set + query a[l] + 2a[l+1] + ... + len*a[r].
// Seg tree: merge shifts the right half's weights by left.len() -> left.w + llen * right.sum + right.w.
// Reusable template: base/PointSegTrees. Without a seg tree: split the weight,
// sum (i - l + 1) * a[i] = sum i * a[i] - (l - 1) * sum a[i] -> two BITs.
public class RangeWeightedSumQueries {
    static class Node {
        int l, r;
        long sum, weightedSum;

        Node(int l, int r, long sum, long weightedSum) {
            this.l = l;
            this.r = r;
            this.sum = sum;
            this.weightedSum = weightedSum;
        }

        int len() {
            return r - l + 1;
        }
    }

    static class SegTree {
        Node[] tree;
        int n;

        SegTree(int[] a) {
            this.n = a.length;
            this.tree = new Node[4 * n + 5];

            build(1, 0, n - 1, a);
        }

        private void build(int idx, int l, int r, int[] a) {
            if (l == r) {
                long v = a[l];
                tree[idx] = new Node(l, r, v, v);
                return;
            }

            int mid = l + (r - l) / 2;
            build(idx * 2, l, mid, a);
            build(idx * 2 + 1, mid + 1, r, a);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private Node merge(Node left, Node right) {
            long llen = left.len();
            long rsumweighted = llen * right.sum + right.weightedSum;
            long allweighted = left.weightedSum + rsumweighted;
            return new Node(
                    left.l,
                    right.r,
                    left.sum + right.sum,
                    allweighted
            );
        }

        private void applySingleIndex(int idx, long data) {
            Node cur = tree[idx];
            cur.sum = data;
            cur.weightedSum = data;
        }


        public void pointSet(int q, long data) {
            pointSet(1, q, data);
        }


        private void pointSet(int idx, int q, long data) {
            Node cur = tree[idx];

            if (q < cur.l || cur.r < q) {
                return;
            }

            if (q <= cur.l && cur.r <= q) {
                applySingleIndex(idx, data);
                return;
            }

            pointSet(idx * 2, q, data);
            pointSet(idx * 2 + 1, q, data);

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

    public List<Long> rangeWeightedSum(int[] a, int[][] qs) {
        List<Long> res = new ArrayList<>();

        SegTree seg = new SegTree(a);
        int qn = qs.length;
        for (int i = 0; i < qn; ++i) {
            int[] q = qs[i];
            int type = q[0];
            if (type == 1) {
                int index = q[1];
                long value = q[2];
                seg.pointSet(index, value);
            } else {
                int left = q[1];
                int right = q[2];
                Node cur = seg.query(left, right);
                res.add(cur.weightedSum);
            }
        }
        return res;
    }
}
