import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// LC 2048. Redo 2026-12-14 (D26 C2 reskin: n <= 1e12, so checking n+1 upward is hopeless; gaps reach ~4e11).
// Generate instead: pick the digit set S (sum of S <= 13, digit d used exactly d times), then DFS over multiset
// permutations choosing by digit value (no duplicates, no dead ends). ~1.07e6 numbers, cost ~ leaves * depth.
// Static, sort once, binary search for the first > n. (2021 version: check n+1 upward, fine for n <= 1e6.)
public class NextGreaterNumericallyBalancedNumber {
    private static boolean init = false;
    private static int lenlimit = 13;
    private static List<Long> cand = new ArrayList<>();

    public int nextBeautifulNumber(int n) {
        if (!init) {
            for (int st = 1; st < (1 << 9) - 1; ++st) {
                for (int len = 1; len <= lenlimit; ++len) {
                    int cntlen = 0;
                    int[] cnt = new int[10];
                    for (int i = 1; i <= 9; ++i) {
                        if (((st >> (i - 1)) & 1) == 1) {
                            cntlen += i;
                            cnt[i] = i;
                        }
                    }
                    if (cntlen != len) {
                        continue;
                    }
                    solve(len, cnt);
                }
            }
            Collections.sort(cand);
            init = true;
        }
        return (int) search(n);
    }

    private long search(int t) {
        int l = 0;
        int u = cand.size() - 1;
        while (l <= u) {
            int mid = l + (u - l) / 2;
            if (cand.get(mid) > t) {
                u = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return cand.get(l);
    }

    private void solve(int limit, int[] cnt) {
        long cur = 0;
        dfs(0, limit, cnt, cur);
    }

    private void dfs(int i, int limit, int[] cnt, long cur) {
        if (i == limit) {
            cand.add(cur);
            return;
        }
        for (int j = 0; j <= 9; ++j) {
            if (cnt[j] > 0) {
                --cnt[j];
                long ncur = cur * 10 + j;
                dfs(i + 1, limit, cnt, ncur);
                ++cnt[j];
            }
        }
    }
}
