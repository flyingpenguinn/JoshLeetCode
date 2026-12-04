// 2927 (also 2928 / 2929). Redo 2026-12-04, 2 WA: the "two kids over the limit" term needs C(3,2) = 3, not 2.
// Stars and bars with upper bounds -> complement + inclusion-exclusion:
// a kid over the limit gets >= limit + 1, so pre-fill limit + 1 and spread the rest freely.
// answer = sum_j (-1)^j * C(3, j) * C(n - j*(limit+1) + 2, 2), terms with negative ball count are 0.
public class DistributeCandiesAmongChildrenIandIIandIII {
    public long distributeCandies(int n, int limit) {

        long v1 = 3 * ballstobox(n - (limit + 1), 3);
        long v2 = 3 * ballstobox(n - 2 * (limit + 1), 3);
        long v3 = ballstobox(n - 3 * (limit + 1), 3);
        long bad = v1 - v2 + v3;
        long all = ballstobox(n, 3);
        return all - bad;
    }

    private long ballstobox(int n, int k) {
        return combi(n + k - 1, k - 1);
    }

    private long combi(int n, int k) {
        if (n <= 0) {
            return 0;
        }
        long up = 1;
        for (int i = 0; i < k; ++i) {
            up *= (n - i);
        }
        long down = 1;
        for (int i = 0; i < k; ++i) {
            down *= (k - i);
        }
        return up / down;
    }
}
