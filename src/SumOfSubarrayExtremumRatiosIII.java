public class SumOfSubarrayExtremumRatiosIII {
    public long extremumRatioSum(int[] a) {
        int n = a.length;
        int i = 0;
        long res = 0;
        while(i<n){
            int j = i;
            while(j<n && a[j]==a[i]){
                ++j;
            }
            long len = j-i;
            long subs = len*(len+1)/2;
            res += subs;
            i = j;
        }
        return res;
    }
}
