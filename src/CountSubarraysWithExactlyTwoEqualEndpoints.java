import java.util.HashSet;
import java.util.Set;

public class CountSubarraysWithExactlyTwoEqualEndpoints {
    public int countSubarrays(int[] a) {
        int n = a.length;
        Set<Integer> seen = new HashSet<>();
        int res = 0;
        for(int ai: a){
            if(seen.contains(ai)){
                ++res;
            }
            seen.add(ai);
        }
        return res;
    }
}
