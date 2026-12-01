// 4129 Count K-Products (2026-12-01, LC new problem, done with coach hints).
// k distinct ints with product n <=> k-1 distinct ints > 1 (pad with 1; merge the two largest to drop one).
// Flip the direction: instead of decomposing each n, DFS over increasing factor sets and mark their products.
// k >= 10 -> 0 since 10! > 1e6. Static prefix tables built once: LC runs all tests in one JVM (per-call rebuild TLEd).
public class CountKProducts {
    private static final int LIMIT = 1000000;
    private static int[][] pre;   // pre[k][i] = number of k-products in [1, i]
    private static boolean[] mark;

    public int countKProducts(int k, int l, int r) {
        if (k >= 10) {
            return 0;
        }
        if (pre == null) {
            pre = new int[10][LIMIT + 1];
            for (int p = 1; p <= 9; ++p) {
                build(p);
            }
        }
        return pre[k][r] - pre[k][l - 1];
    }

    private static void build(int k) {
        mark = new boolean[LIMIT + 1];
        dfs(1, 1, LIMIT, k - 1);
        for (int i = 1; i <= LIMIT; ++i) {
            pre[k][i] = pre[k][i - 1] + (mark[i] ? 1 : 0);
        }
    }

    private static void dfs(int last, long cur, int limit, int rem) {
        if (rem == 0) {
            mark[(int) cur] = true;
            return;
        }
        for (int next = last + 1; ; ++next) {
            long ncur = cur;
            for (int p = next; p <= next + rem - 1; ++p) {
                ncur *= p;
            }
            if (ncur > limit) {
                break;
            }
            dfs(next, cur * next, limit, rem - 1);
        }
    }

    public static void main(String[] args) {
        CountKProducts s = new CountKProducts();
        System.out.println(s.countKProducts(3, 1, 12));     // 4
        System.out.println(s.countKProducts(4, 120, 128));  // 3
    }
}
