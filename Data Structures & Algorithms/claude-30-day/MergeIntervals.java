/*
Given an array of intervals where intervals[i] = [start_i, end_i], merge all overlapping intervals, and return an array of the non-overlapping intervals that cover all the intervals in the input.

You may return the answer in any order.

Note: Intervals are non-overlapping if they have no common point. For example, [1, 2] and [3, 4] are non-overlapping, but [1, 2] and [2, 3] are overlapping.

Example 1:

Input: intervals = [[1,3],[1,5],[6,7]]

Output: [[1,5],[6,7]]
Example 2:

Input: intervals = [[1,2],[2,3]]

Output: [[1,3]]
Constraints:

1 <= intervals.length <= 1000
intervals[i].length == 2
0 <= start <= end <= 1000
 */

import java.util.*;

public class MergeIntervals {
    static int[][] merge(int[][] intervals) {
        Arrays.sort(intervals, (a,b) -> Integer.compare(a[0], b[0])); //sort the intervals based on start times

        ArrayList<int[]> res = new ArrayList<>();

        for(int interval[]: intervals) {
            if(res.isEmpty() || res.get(res.size()-1)[1] < interval[0]) {
                res.add(new int[] {interval[0], interval[1]});
            } else {
                int[] lastInterval = res.get(res.size()-1);
                lastInterval[1] = Math.max(lastInterval[1], interval[1]);
            }
        }

        return res.toArray(new int[0][]);
    }
}
