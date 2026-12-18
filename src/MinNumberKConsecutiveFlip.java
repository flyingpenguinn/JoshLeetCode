// 995. Josh's first own solve, redo 2026-12-18 (2020 file was an empty stub).
// Leftmost 0 is forced to start a flip window; difference array tracks active flips, parity = XOR applied.
public class MinNumberKConsecutiveFlip {
    public int minKBitFlips(int[] a, int k) {
        int n = a.length;
        int[] f = new int[n+k+1];
        int sum = 0;
        int res = 0;
        for(int i=0; i<n; ++i){
            sum += f[i];
            int cv = a[i];
            int summod = sum%2;
            int realcv = cv ^ summod;
            if(realcv == 0){
                if(i+k-1>=n){
                    return -1;
                }
                ++res;
                ++sum;
                f[i+k] = -1;
            }
        }
        return res;
    }
}
