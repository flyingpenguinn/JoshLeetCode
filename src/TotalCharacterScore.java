public class TotalCharacterScore {
    public int calculateScore(String w, String cs, int[] limits) {
        int[] lm = new int[26];
        int cn = cs.length();
        for(int i=0; i<cn; ++i){
            int cind = cs.charAt(i) -'a';
            lm[cind] = limits[i];
        }
        int res = 0;
        int n = w.length();
        for(int i=0; i<n; ++i){
            char wc = w.charAt(i);
            int wcind = wc-'a';
            if(lm[wcind]>0){
                ++res;
                --lm[wcind];
            }
        }
        return res;
    }
}
