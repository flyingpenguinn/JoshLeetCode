public class MaxLevelWithinTime {
    // Weekly 534 Q1
    // trap: the level is capped at 100
    public int maxLevel(int x, int fr, int sr, int t) {
        while(true){
            if(t==0){
                break;
            }
            if(x>=100){
                break;
            }
            if(x<70){
                if(t>=fr){
                    t-=fr;
                    ++x;
                }else{
                    break;
                }
            }else{
                if(t>=sr){
                    t-=sr;
                    ++x;
                }else{
                    break;
                }
            }
        }
        return x;
    }
}
