package base;

public class SparseTable {
    int[][] sp;
    int[] lg;

    public SparseTable(int[] a) {
        int n = a.length;
        lg = new int[n + 1];
        for (int i = 2; i <= n; ++i) {
            lg[i] = lg[i / 2] + 1;
        }
        int K = lg[n] + 1;
        sp = new int[K][n];
        sp[0] = a.clone();
        for (int k = 1; k < K; ++k) {
            for (int i = 0; i + (1 << k) <= n; ++i) {
                sp[k][i] = Math.max(sp[k - 1][i], sp[k - 1][i + (1 << (k - 1))]);
            }
        }
    }

    public int qmax(int l, int r) {
        int k = lg[r - l + 1];
        return Math.max(sp[k][l], sp[k][r - (1 << k) + 1]);
    }
}
