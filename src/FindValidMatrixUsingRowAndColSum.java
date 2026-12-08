// 1605. Redo 2026-12-08, one shot (used to be painful).
// Baseline + repair: put every row sum in column 0, then sweep columns left to right.
// Walking down column j, once the running sum exceeds cs[j], push the excess of that cell to column j+1 (same row).
// Never negative: before adding res[i][j] the running sum was <= cs[j], so diff <= res[i][j].
// Conservation: column j holds sum(rs) - sum(cs[0..j-1]) >= cs[j], so capping leaves exactly cs[j];
// the last column holds exactly cs[n-1], so nothing is pushed past the end.
public class FindValidMatrixUsingRowAndColSum {
    public int[][] restoreMatrix(int[] rs, int[] cs) {
        int m = rs.length;
        int n = cs.length;
        int[][] res = new int[m][n];
        for (int i = 0; i < m; ++i) {
            res[i][0] = rs[i];
        }
        for (int j = 0; j < n; ++j) {
            int ct = cs[j];
            int csum = 0;
            for (int i = 0; i < m; ++i) {
                csum += res[i][j];
                if (csum > ct) {
                    int diff = csum - ct;
                    res[i][j + 1] += diff;
                    res[i][j] -= diff;
                    csum -= diff;
                }
            }
        }
        return res;
    }
}
