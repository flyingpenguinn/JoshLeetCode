import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CountSubarraysAndEqualsGcd {
    // Weekly 534 Q3. redo later
    // fix the right end, carry (and, gcd) -> count. the condition compares both values of the same left end,
    // so they must be one key. each changes O(log V) times as l moves left, so there are O(log V) keys
    private long gcd(long a, long b){
        return b==0?a:gcd(b, a%b);
    }

    public long countSubarrays(int[] a) {
        int n = a.length;
        Map<List<Long>, Long> cnt = new HashMap<>();
        long res = 0;
        for(int i=0; i<n; ++i){
            long v = a[i];
            Map<List<Long>, Long> cur = new HashMap<>();
            for(List<Long> k: cnt.keySet()){
                long v1 = k.get(0);
                long v2 = k.get(1);
                long nv1 = v1&v;
                long nv2 = gcd(v2, v);
                long oldcnt = cnt.get(k);
                var nk = List.of(nv1, nv2);
                cur.put(nk, cur.getOrDefault(nk, 0L)+oldcnt);
            }
            var ck = List.of(v,v);
            cur.put(ck, cur.getOrDefault(ck, 0L)+1L);
            for(var k: cur.keySet()){
                if(k.get(0).equals(k.get(1))){
                    res += cur.get(k);
                }
            }
            cnt = cur;
        }
        return res;
    }
}
