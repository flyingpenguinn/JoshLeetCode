public class TimeNeededToReceiveCandy {
    public int candyDistribution(int a, int b) {
        int res = 0;
        while(b>=0){            
            int eatena = Math.min(a, 4);
            a -= eatena;
            int resta = 4-eatena;
            int bgot = 8+resta;
            if(b<bgot){
                break;
            }
            b -= bgot;
            res += 5;
        }
        return res;
    }
}
