import java.util.HashSet;
import java.util.Set;

public class FindTheMirrorException {
    public int findMirrorException(int[] a) {
        int n = a.length;
        Set<Integer> set = new HashSet<>();
        for(int i=0; i<n; ++i){
            set.add(a[i]);
        }
        for(int i=0; i<n; ++i){
            int rev = getrev(a[i]);
           // System.out.println(a[i]+" "+rev);
            if(!set.contains(rev)){
                return a[i];
            }
        }
        return -1;
    }

    private int getrev(int num){
        String str = String.valueOf(num);
        String rev = new StringBuilder(str).reverse().toString();
        return Integer.valueOf(rev);
    }
}
