import java.util.ArrayList;
import java.util.List;

public class MinPermutationDiffOfAnagrams {
    // Weekly 534 Q2
    // per letter, pair the indices in sorted order: uncrossing two pairs never costs more
    public long findPermutationDifference(String s, String t) {
        int n = s.length();
        List<Integer>[] is = new ArrayList[26];
        List<Integer>[] it = new ArrayList[26];
        for(int i=0; i<26; ++i){
            is[i] = new ArrayList<>();
            it[i] = new ArrayList<>();
        }
        for(int i=0; i<n; ++i){
            int cind = s.charAt(i)-'a';
            is[cind].add(i);
            int tind = t.charAt(i)-'a';
            it[tind].add(i);
        }
        long res = 0;
        for(int i=0; i<26; ++i){
            List<Integer> l1 = is[i];
            List<Integer> l2 = it[i];
            for(int j=0; j<l1.size(); ++j){
                long cdiff = Math.abs(l1.get(j) - l2.get(j));
                res += cdiff;
            }
        }
        return res;
    }
}
