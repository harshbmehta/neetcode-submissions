import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
/*
Input: schedule — a List<List<Interval>> of length $K$ (number of employees), where schedule.get(i) is sorted by start and internally non-overlapping.

Output: A sorted List<Interval> of common free intervals with positive length (start < end). Infinite intervals ((-∞, firstStart) and (lastEnd, +∞)) are excluded.

Example:
schedule = [[[1, 2], [5, 6]], [[1, 3]], [[4, 10]]]
All busy intervals sorted: [1, 2], [1, 3], [4, 10], [5, 6]
Merged busy timeline: [1, 3] and [4, 10]
Common Free Time: [[3, 4]]

 */
public class EmployeeFreeTime {
    public List<Interval> employeeFreeTime(List<List<Interval>> schedule) {
        List<Interval> allIntervals = new ArrayList<>();

        for(List<Interval> interval: schedule) {
            allIntervals.addAll(interval); //adding all the intervals
        }

        if(allIntervals.size() <= 1) return new ArrayList<>();

        allIntervals.sort(Comparator.comparingInt(a -> a.start));
        List<Interval> freeTime = new ArrayList<>();

        int endTime = allIntervals.get(0).end;

        for(int i=1; i<allIntervals.size();i++) {
            if(endTime < allIntervals.get(i).start) {
                freeTime.add(new Interval(endTime, allIntervals.get(i).start));
            }

            endTime = Math.max(endTime, allIntervals.get(i).end);
        }

        return freeTime;
    }

    public static class Interval {
        public int start;
        public int end;

        public Interval() {}

        public Interval(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    public static void main(String[] args) {
        EmployeeFreeTime eft = new EmployeeFreeTime();
        List<List<Interval>> schedule = new ArrayList<>();
        schedule.add(List.of(new Interval(1, 2), new Interval(5, 6)));
        schedule.add(List.of(new Interval(1, 3)));
        schedule.add(List.of(new Interval(4, 10)));

        List<Interval> freeTime = eft.employeeFreeTime(schedule);
        for (Interval interval : freeTime) {
            System.out.println("[" + interval.start + ", " + interval.end + "]");
        }
    }
}
