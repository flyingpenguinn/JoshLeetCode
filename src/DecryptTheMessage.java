public class DecryptTheMessage {
    public String decryptMessage(String s) {
        String[] ss = s.split(" ");
        StringBuilder res = new StringBuilder();
        for(String each: ss){
            int keystart = each.indexOf("#");
            String move = each.substring(keystart+1);
            int moves = Integer.valueOf(move);
            StringBuilder sb = new StringBuilder();
            for(int i=0; i<keystart; ++i){
                char ec = each.charAt(i);
                int ecind = ec-'a';
                int shifted = ((ecind - moves)%26 + 26)%26;
                char nc = (char)('a'+shifted);
                sb.append(nc);
            }
            if(!res.isEmpty()){
                res.append(" ");
            }
            res.append(sb);
        }
        return res.toString();
    }
}
