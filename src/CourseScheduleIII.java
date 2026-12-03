import java.util.Arrays;
import java.util.Collections;
import java.util.PriorityQueue;

// 630 Course Schedule III. Redo 2026-12-03 (2 WA).
// Exchange 1 (order): a feasible set can always be taken in deadline order (adjacent swap: the course moved later
// ends at T <= y_b < y_a). Exchange 2 (choice): if the new course does not fit, swap it with the longest taken one
// only when it is SHORTER - same count, less total time. "Can it fit after the swap" is the wrong test (WA 2):
// swapping in a longer course keeps the count but leaves less room for later courses.
public class CourseScheduleIII {
    public int scheduleCourse(int[][] a) {
        int n = a.length;
        Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        int cend = 0;
        for (int i = 0; i < n; ++i) {
            int dur = a[i][0];
            int end = a[i][1];
            if (cend + dur > end) {
                if (pq.isEmpty()) {
                    continue;
                }
                int longest = pq.poll();
                if (longest > dur) {
                    pq.offer(dur);
                    cend = cend - longest + dur;
                } else {
                    pq.offer(longest);
                }
            } else {
                pq.offer(dur);
                cend += dur;
            }
        }
        return pq.size();
    }
}
