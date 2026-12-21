import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

// 2060. daily 2026-12-21: signed delta (> 0: s has unmatched wildcards, < 0: t has), read digits first, then branch on delta.
public class CheckIfOriginalExist {
    private static Boolean[][][] dp;

    public boolean possiblyEquals(String s, String t) {
        if (dp == null) {
            dp = new Boolean[42][42][2000];
        }
        int sn = s.length();
        int tn = t.length();
        for (int i = 0; i <= sn; ++i) {
            for (int j = 0; j <= tn; ++j) {

                Arrays.fill(dp[i][j], null);

            }
        }
        return solve(s.toCharArray(), t.toCharArray(), 0, 0, 0);
    }

    private int OFFSET = 1000;

    private boolean solve(char[] s, char[] t, int i, int j, int delta) {
        int sn = s.length;
        int tn = t.length;
        if (i == sn && j == tn) {
            return delta == 0 ? true : false;
        } else if (i == sn || j == tn) {
            if (delta == 0) {
                return false;
            }
        }
        if (dp[i][j][delta + OFFSET] != null) {
            return dp[i][j][delta + OFFSET];
        }
        boolean res = false;
        boolean sdigit = i == sn ? false : Character.isDigit(s[i]);
        boolean tdigit = j == tn ? false : Character.isDigit(t[j]);
        if (sdigit) {
            int k = i;
            int cnum = 0;
            while (k < sn && Character.isDigit(s[k])) {
                cnum = cnum * 10 + (s[k] - '0');
                boolean later = solve(s, t, k + 1, j, delta + cnum);
                if (later) {
                    res = true;
                    break;
                }
                ++k;
            }
        } else if (tdigit) {
            int k = j;
            int cnum = 0;
            while (k < tn && Character.isDigit(t[k])) {
                cnum = cnum * 10 + (t[k] - '0');
                boolean later = solve(s, t, i, k + 1, delta - cnum);
                if (later) {
                    res = true;
                    break;
                }
                ++k;
            }
        } else if (delta > 0) {
            if (j < tn) {
                res = solve(s, t, i, j + 1, delta - 1);
            }

        } else if (delta < 0) {
            if (i < sn) {
                res = solve(s, t, i + 1, j, delta + 1);
            }
        } else {
            if (s[i] == t[j]) {
                res = solve(s, t, i + 1, j + 1, delta);
            }
        }
        dp[i][j][delta + OFFSET] = res;
        return res;
    }
}

// 2021-11-02 version

class CheckIfOriginalExistOld {
    private Boolean[][][] dp;
    public boolean possiblyEquals(String s1, String s2) {
        int s1n = s1.length();
        int s2n = s2.length();
        dp = new Boolean[s1n+1][s2n+1][2000];
        return solve(s1.toCharArray(), s2.toCharArray(), 0, 0, 0);
    }

    private boolean isDigit(char c){
        return Character.isDigit(c);
    }

    private boolean solve(char[] s1, char[] s2, int i, int j, int k){
    //    System.out.println(k);
        boolean res = false;
        int s1n = s1.length;
        int s2n = s2.length;
        if(i==s1n && j==s2n){
            return k==0;
        }
        if(dp[i][j][k+1000] != null){
            return dp[i][j][k+1000];
        }
        if(i<s1n && isDigit(s1[i])){
            int p = i;
            int num = 0;
            while(p<s1n && isDigit(s1[p])){
                num = num*10+ (s1[p]-'0');
                ++p;
                boolean cur = solve(s1, s2, p, j, k+num);
                if(cur){
                    res= true;
                    break;
                }
            }
        }else if(j<s2n && isDigit(s2[j])){
            int p = j;
            int num = 0;
            while(p<s2n && isDigit(s2[p])){
                num = num*10+ (s2[p]-'0');
                ++p;
                boolean cur = solve(s1, s2, i, p, k-num);
                if(cur){
                    res = true;
                    break;
                }
            }
        }else{
            if(k==0 && i<s1n && j<s2n){
                res = (s1[i]!=s2[j])? false: solve(s1, s2, i+1, j+1, k);
            }
            else if(k>0 && j<s2n){
                res = solve(s1, s2, i, j+1, k-1);
            }else if(k<0 && i<s1n){
                res = solve(s1, s2, i+1, j, k+1);
            }else{
                res = false;
            }
        }
        dp[i][j][k+1000] = res;
        return res;
    }
    public static void main(String[] args) {
        System.out.println(new CheckIfOriginalExistOld().possiblyEquals("889v899u999v889u989v989u889u888v889u889u", "998v898v999v998v898v998v889v889u888v898u"));
    }
}
