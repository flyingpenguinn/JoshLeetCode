// Weekly 532 Q1 (2026-12-12, zero AI). Gap 1 is not prime, so no two adjacent indices: at most ceil(n/2);
// taking every other index (gap 2) reaches it. O(1).
public class LongestGoodSubseqPrimeIndexGap {
    public int longestGoodSubsequence(int[] a) {
        int n = a.length;
        return (n + 1) / 2;
    }
}
