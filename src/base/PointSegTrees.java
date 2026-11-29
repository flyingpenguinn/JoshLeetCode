package base;

// Seg tree with point update + range query, no lazy. Range-update version: RangeSegTrees.
// From Weekly 530 Q4 (weighted range sum): Node carries the aggregates, merge combines them.
// To reuse: change the fields in Node, leaf() and merge(). Everything else stays.
public class PointSegTrees {
    static class Node {
        int l, r;
        long sum, weightedSum; // weightedSum = 1*a[l] + 2*a[l+1] + ... + len*a[r]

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

        private Node leaf(int i, long v) {
            return new Node(i, i, v, v);
        }

        // the only place that knows how two halves combine.
        // weighted sum: every weight in the right half shifts by left.len()
        private Node merge(Node left, Node right) {
            long llen = left.len();
            return new Node(
                    left.l,
                    right.r,
                    left.sum + right.sum,
                    left.weightedSum + llen * right.sum + right.weightedSum
            );
        }

        private void build(int idx, int l, int r, int[] a) {
            if (l == r) {
                tree[idx] = leaf(l, a[l]);
                return;
            }
            int mid = l + (r - l) / 2;
            build(idx * 2, l, mid, a);
            build(idx * 2 + 1, mid + 1, r, a);
            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        public void pointSet(int q, long v) {
            pointSet(1, q, v);
        }

        private void pointSet(int idx, int q, long v) {
            Node cur = tree[idx];
            if (q < cur.l || cur.r < q) {
                return;
            }
            if (cur.l == cur.r) {
                tree[idx] = leaf(q, v);
                return;
            }
            pointSet(idx * 2, q, v);
            pointSet(idx * 2 + 1, q, v);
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
}
