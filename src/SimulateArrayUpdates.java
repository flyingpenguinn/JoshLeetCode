import java.util.Arrays;

// Weekly 531 Q1 (2026-12-05, zero AI). Direct simulation, O(n * k).
public class SimulateArrayUpdates {
    public int[] simulateArray(int[] a, int k) {
        int n = a.length;
        while (k > 0) {
            int[] updated = Arrays.copyOf(a, n);
            for (int i = 0; i < n; ++i) {
                if (i > 0 && a[i] > a[i - 1]) {
                    ++updated[i];
                }
                if (i < n - 1 && a[i] <= a[i + 1]) {
                    --updated[i];
                }
            }
            a = updated;
            --k;
        }
        return a;
    }
}
