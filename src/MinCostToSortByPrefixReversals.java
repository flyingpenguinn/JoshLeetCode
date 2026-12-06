import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

// Weekly 531 Q4 (2026-12-05, zero AI). n <= 8 -> at most 8! = 40320 states: Dijkstra over permutations,
// each allowed prefix reversal is an edge with weight cost[i].
public class MinCostToSortByPrefixReversals {
    private List<Integer> rev(List<Integer> a, int len) {
        int n = a.size();
        List<Integer> res = new ArrayList<>();
        for (int i = len - 1; i >= 0; --i) {
            res.add(a.get(i));
        }
        for (int i = len; i < n; ++i) {
            res.add(a.get(i));
        }
        return res;
    }

    private boolean sorted(List<Integer> a) {
        int n = a.size();
        for (int i = 0; i + 1 < n; ++i) {
            if (a.get(i) > a.get(i + 1)) {
                return false;
            }
        }
        return true;
    }

    private class Item {
        List<Integer> a;
        int cd;

        public Item(List<Integer> a, int cd) {
            this.a = a;
            this.cd = cd;
        }
    }

    public int sortArray(int[] a, int[] pre, int[] cost) {
        int n = a.length;
        PriorityQueue<Item> q = new PriorityQueue<>((x, y) -> Integer.compare(x.cd, y.cd));
        List<Integer> initlist = tolist(a);
        q.offer(new Item(initlist, 0));
        Map<List<Integer>, Integer> dist = new HashMap<>();
        dist.put(initlist, 0);
        int Max = (int) 1e9;
        while (!q.isEmpty()) {
            Item top = q.poll();
            List<Integer> list = top.a;
            int cd = top.cd;
            if (sorted(list)) {
                return cd;
            }
            if (dist.get(list) != cd) {
                continue;
            }
            for (int i = 0; i < pre.length; ++i) {
                int clen = pre[i];
                List<Integer> next = rev(list, clen);
                int nd = cd + cost[i];
                if (dist.getOrDefault(next, Max) > cd + cost[i]) {
                    dist.put(next, nd);
                    q.offer(new Item(next, nd));
                }
            }
        }
        return -1;
    }

    private List<Integer> tolist(int[] a) {
        List<Integer> res = new ArrayList<>();
        for (int ai : a) {
            res.add(ai);
        }
        return res;
    }
}
