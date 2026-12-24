/*
LC#319
There are n bulbs that are initially off. You first turn on all the bulbs. Then, you turn off every second bulb. On the third round, you toggle every third bulb (turning on if it's off or turning off if it's on). For the i-th round, you toggle every i bulb. For the n-th round, you only toggle the last bulb. Find how many bulbs are on after n rounds.

Example:

Input: 3
Output: 1
Explanation:
At first, the three bulbs are [off, off, off].
After first round, the three bulbs are [on, on, on].
After second round, the three bulbs are [on, off, on].
After third round, the three bulbs are [on, off, off].

So you should return 1, because there is only one bulb is on.
 */
public class BulbSwitcher {
    // daily 2026-12-23. Bulb i is toggled once per factor of i, so it ends on iff i has an odd number of factors.
    // Factors pair up as (d, i / d), so the count is odd only when d == i / d, i.e. i is a perfect square.
    public int bulbSwitch(int n) {
        int res = 0;
        for (long x = 1; x * x <= n; ++x) {
            ++res;
        }
        return res;
    }
}

class BulbSwitcherSqrt {
    // odd number of factors
    public int bulbSwitch(int n) {
        return (int) Math.sqrt(n);

    }
}
