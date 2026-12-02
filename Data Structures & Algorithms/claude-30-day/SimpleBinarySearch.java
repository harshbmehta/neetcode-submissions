public class SimpleBinarySearch {
    public int findNumberSortedArray(int[] sortedArr, int target) {
        int lo = 0, hi = sortedArr.length - 1;                 // invariant: if target exists, it is in sortedArr[lo..hi]
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (sortedArr[mid] == target) return mid;
        if (sortedArr[mid] < target) lo = mid + 1; else hi = mid - 1;
    }
    return -1; 
    }
}
