import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// 2301. redo 2026-12-08 (daily): brute force over every start, O(n*m) = 2.5e7 worst case.
// mapping [old,new] replaces old in t -> check m[tc] contains sc.
// one WA first: forgot the window bound i+tn-1 < sn.
public class MatchingSubstringAfterReplacement {
    public boolean matchReplacement(String s, String t, char[][] mappings) {
        int sn = s.length();
        int tn = t.length();
        Map<Character, Set<Character>> m = new HashMap<>();
        for (char[] cm : mappings) {
            char oldc = cm[0];
            char newc = cm[1];
            m.computeIfAbsent(oldc, p -> new HashSet<>()).add(newc);
        }
        for (int i = 0; i + tn - 1 < sn; ++i) {
            boolean bad = false;
            for (int j = 0; j < tn; ++j) {
                char sc = s.charAt(i + j);
                char tc = t.charAt(j);
                if (sc != tc) {
                    if (!m.getOrDefault(tc, Set.of()).contains(sc)) {
                        bad = true;
                        break;
                    }
                }
            }
            if (!bad) {
                return true;
            }
        }
        return false;
    }
}
