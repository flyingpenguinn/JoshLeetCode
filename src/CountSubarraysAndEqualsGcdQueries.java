import java.util.*;

public class CountSubarraysAndEqualsGcdQueries {
    // LC 4156, Weekly 534 Q4. redo 2027-01-01, hints on the offline part, code one shot.
    // Fix r: every (and, gcd) pair owns one range [p, q] of left ends, about 60 pairs. Pairs with and == gcd are good: +1 on [p, q].
    // A subarray [x, y] is inside [l, r] iff x >= l and y <= r. Sorting queries by r takes care of y, so the answer is sum(cnt[l..r]).
    // Add the ranges of r first, then answer the queries ending at r.
    static class Node {
        int l, r;
        long sum;

        Node(int l, int r, long sum) {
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
        long[] lazy;
        int n;

        SegTree(int[] a) {
            this.n = a.length;
            this.tree = new Node[4 * n + 5];
            this.lazy = new long[4 * n + 5];
            build(1, 0, n - 1, a);
        }

        private void build(int idx, int l, int r, int[] a) {
            if (l == r) {
                long v = a[l];
                tree[idx] = new Node(l, r, v);
                return;
            }

            int mid = l + (r - l) / 2;
            build(idx * 2, l, mid, a);
            build(idx * 2 + 1, mid + 1, r, a);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private Node merge(Node left, Node right) {
            return new Node(
                    left.l,
                    right.r,
                    left.sum + right.sum
            );
        }

        private void apply(int idx, long delta) {
            Node cur = tree[idx];

            cur.sum += delta * cur.len();

            lazy[idx] += delta;
        }

        private void push(int idx) {
            if (lazy[idx] == 0) {
                return;
            }

            long delta = lazy[idx];

            apply(idx * 2, delta);
            apply(idx * 2 + 1, delta);

            lazy[idx] = 0;
        }

        public void pointAdd(int q, long delta) {
            rangeAdd(1, q, q, delta);
        }

        public void rangeAdd(int ql, int qr, long delta) {
            rangeAdd(1, ql, qr, delta);
        }

        private void rangeAdd(int idx, int ql, int qr, long delta) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return;
            }

            if (ql <= cur.l && cur.r <= qr) {
                apply(idx, delta);
                return;
            }

            push(idx);

            rangeAdd(idx * 2, ql, qr, delta);
            rangeAdd(idx * 2 + 1, ql, qr, delta);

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

    class Key {
        final long andv;
        final long gcdv;

        public Key(long andv, long gcdv) {
            this.andv = andv;
            this.gcdv = gcdv;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Key key = (Key) o;
            return andv == key.andv && gcdv == key.gcdv;
        }

        @Override
        public int hashCode() {
            return Objects.hash(andv, gcdv);
        }
    }

    private long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public long[] countSubarrays(int[] a, int[][] queries) {
        int n = a.length;
        Map<Key, int[]> am = new HashMap<>();
        int[] cnt = new int[n];
        SegTree seg = new SegTree(cnt);
        int qn = queries.length;
        int[][] nq = new int[qn][3];
        for (int i = 0; i < qn; ++i) {
            nq[i][0] = queries[i][0];
            nq[i][1] = queries[i][1];
            nq[i][2] = i;
        }
        Arrays.sort(nq, (x, y) -> Integer.compare(x[1], y[1]));
        int qi = 0;
        long[] res = new long[qn];
        for (int i = 0; i < n; ++i) {
            long v = a[i];
            Map<Key, int[]> newam = new HashMap<>();
            for (Key oldk : am.keySet()) {
                long newAnd = oldk.andv & v;
                long newgcd = gcd(oldk.gcdv, v);
                int oldstart1 = am.get(oldk)[0];
                int oldend1 = am.get(oldk)[1];
                Key newk = new Key(newAnd, newgcd);
                if (newam.containsKey(newk)) {
                    int newstart1 = newam.get(newk)[0];
                    int newend1 = newam.get(newk)[1];
                    newam.get(newk)[0] = Math.min(oldstart1, newstart1);
                    newam.get(newk)[1] = Math.max(oldend1, newend1);
                } else {
                    newam.put(newk, new int[]{oldstart1, oldend1});
                }
            }
            Key ck = new Key(v, v);
            if (newam.containsKey(ck)) {
                newam.get(ck)[1] = i;
            } else {
                newam.put(ck, new int[]{i, i});
            }
            for (Key newk : newam.keySet()) {
                if (newk.andv == newk.gcdv) {
                    int cstart = newam.get(newk)[0];
                    int cend = newam.get(newk)[1];
                    seg.rangeAdd(cstart, cend, 1);
                }
            }
            while (qi < qn && i == nq[qi][1]) {
                int qstart = nq[qi][0];
                int qindex = nq[qi][2];
                long cres = seg.query(qstart, i).sum;
                res[qindex] = cres;
                ++qi;
            }
            am = newam;
        }
        return res;
    }
}

class CountSubarraysAndEqualsGcdQueries20261226 {
    // Weekly 534 Q4. redo later
    // queries sorted by r. for each r the good left ends form O(log V) intervals: add 1 on each.
    // cnt[l] = good subarrays starting at l and ending <= r, so the answer is sum(cnt[l..r])
    static class State {
        int andv, gcdv, left;

        State(int andv, int gcdv, int left) {
            this.andv = andv;
            this.gcdv = gcdv;
            this.left = left;
        }
    }

    private int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public long[] countSubarrays(int[] nums, int[][] queries) {
        int n = nums.length;
        int qn = queries.length;
        int[][] nq = new int[qn][3];

        for (int i = 0; i < qn; ++i) {
            nq[i][0] = queries[i][0];
            nq[i][1] = queries[i][1];
            nq[i][2] = i;
        }

        Arrays.sort(nq, (x, y) -> Integer.compare(x[1], y[1]));

        SegTree seg = new SegTree(new int[n]);
        List<State> prev = new ArrayList<>();
        long[] res = new long[qn];
        int qi = 0;

        for (int r = 0; r < n; ++r) {
            int v = nums[r];
            List<State> cur = new ArrayList<>();
            cur.add(new State(v, v, r));

            for (State st : prev) {
                int andv = st.andv & v;
                int gcdv = gcd(st.gcdv, v);

                State last = cur.get(cur.size() - 1);

                if (last.andv == andv && last.gcdv == gcdv) {
                    last.left = st.left;
                }
                else {
                    cur.add(new State(andv, gcdv, st.left));
                }
            }

            for (int j = 0; j < cur.size(); ++j) {
                State st = cur.get(j);
                int l = st.left;
                int h = j == 0 ? r : cur.get(j - 1).left - 1;

                if (st.andv == st.gcdv) {
                    seg.rangeAdd(l, h, 1);
                }
            }

            while (qi < qn && nq[qi][1] == r) {
                int l = nq[qi][0];
                int index = nq[qi][2];
                res[index] = seg.query(l, r).sum;
                ++qi;
            }

            prev = cur;
        }

        return res;
    }

    static class Node {
        int l, r;
        long min, max, sum;

        Node(int l, int r, long min, long max, long sum) {
            this.l = l;
            this.r = r;
            this.min = min;
            this.max = max;
            this.sum = sum;
        }

        int len() {
            return r - l + 1;
        }
    }

    static class SegTree {
        Node[] tree;
        long[] lazy;
        int n;

        SegTree(int[] a) {
            this.n = a.length;
            this.tree = new Node[4 * n + 5];
            this.lazy = new long[4 * n + 5];
            build(1, 0, n - 1, a);
        }

        private void build(int idx, int l, int r, int[] a) {
            if (l == r) {
                long v = a[l];
                tree[idx] = new Node(l, r, v, v, v);
                return;
            }

            int mid = l + (r - l) / 2;
            build(idx * 2, l, mid, a);
            build(idx * 2 + 1, mid + 1, r, a);

            tree[idx] = merge(tree[idx * 2], tree[idx * 2 + 1]);
        }

        private Node merge(Node left, Node right) {
            return new Node(
                    left.l,
                    right.r,
                    Math.min(left.min, right.min),
                    Math.max(left.max, right.max),
                    left.sum + right.sum
            );
        }

        private void apply(int idx, long delta) {
            Node cur = tree[idx];

            cur.min += delta;
            cur.max += delta;
            cur.sum += delta * cur.len();

            lazy[idx] += delta;
        }

        private void push(int idx) {
            if (lazy[idx] == 0) {
                return;
            }

            long delta = lazy[idx];

            apply(idx * 2, delta);
            apply(idx * 2 + 1, delta);

            lazy[idx] = 0;
        }

        public void pointAdd(int q, long delta){
            rangeAdd(1, q, q, delta);
        }

        public void rangeAdd(int ql, int qr, long delta) {
            rangeAdd(1, ql, qr, delta);
        }

        private void rangeAdd(int idx, int ql, int qr, long delta) {
            Node cur = tree[idx];

            if (qr < cur.l || cur.r < ql) {
                return;
            }

            if (ql <= cur.l && cur.r <= qr) {
                apply(idx, delta);
                return;
            }

            push(idx);

            rangeAdd(idx * 2, ql, qr, delta);
            rangeAdd(idx * 2 + 1, ql, qr, delta);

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
}
