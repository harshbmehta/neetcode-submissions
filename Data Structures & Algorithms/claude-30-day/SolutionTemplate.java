import java.util.*;

public class SolutionTemplate {
    // solve here
    static int solve(int[] nums) { return 0; }

    static void check(Object actual, Object expected) {
        System.out.println(Objects.equals(actual, expected) ? "PASS" : "FAIL: got " + actual + ", expected " + expected);
    }

    public static void main(String[] args) {
        check(solve(new int[]{1, 2, 3}), 0); // edge cases first: empty, one element, duplicates
    }
