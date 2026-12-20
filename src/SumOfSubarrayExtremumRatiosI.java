public class SumOfSubarrayExtremumRatiosI {
    public double extremumRatioSum(int[] a) {
        int n = a.length;
        double res = 0;
        for(int i=0; i<n; ++i){
            double mx = a[i];
            double mn = a[i];
            for(int j=i; j<n; ++j){
                mx = Math.max(mx, a[j]);
                mn = Math.min(mn, a[j]);
                double cr = mx/mn;
                res += cr;
            }
        }
        return res;
    }
}
