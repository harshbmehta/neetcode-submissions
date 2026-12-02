import java.util.*;

public class InsertInterval {
    static int[][] insert(int[][] intervals, int[] newInterval) {
        ArrayList<int[]> res = new ArrayList<>();
        int idx=0;
        for(int[] interval: intervals) {
            if(interval[1] < newInterval[0]) {
                res.add(new int[] {interval[0], interval[1]});
                idx++;
            } else {
                break;
            }
        }

        for(int i=idx; i<intervals.length; i++) {
            if(!res.isEmpty()) {
                
            }
        }
        


    }
}
