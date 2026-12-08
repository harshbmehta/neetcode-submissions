import java.util.*;

public class SubsetsBacktrackingIteration {
    public List<List<Integer>> findSubSets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());

        for(int n: nums) {
            int size = res.size();
            for(int i=0; i<size; i++) {
                List<Integer> subset = res.get(i);
                subset.add(n);
                res.add(new ArrayList<>(subset));
            }
        }
        return res;
    }
}
