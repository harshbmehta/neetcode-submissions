
/*

Elevation Map: height = [0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1]

  3 |               █
  2 |       █ ~ ~ ~ █ █ ~ █
  1 |   █ ~ █ █ ~ █ █ █ █ █ █
  0 +─────────────────────────────
      0 1 2 3 4 5 6 7 8 9 10 11
            ▲   ▲
            │   └── At i = 5 (height = 0):
            │       maxLeft = 2 (at idx 3), maxRight = 3 (at idx 7)
            │       water[5] = min(2, 3) - 0 = 2 units (~)



// Invariant:
// 1. `leftMax = max(height[0 .. left])` and `rightMax = max(height[right .. n - 1])`.
// 2. Always advance the side with the smaller running max because its trapped water
//    is strictly bounded by that smaller wall regardless of unseen middle bars.

*/
public class TrappingRainWater {
    public int trap(int[] height) {
        if (height == null || height.length < 3) {
            return 0;
        }

        int left = 0;
        int right = height.length-1;
        int leftMax = height[left];
        int rightMax = height[right];
        int totalWater = 0;

        while(left<right) {
            if(leftMax<rightMax) {
                left++;
                leftMax = Math.max(leftMax, height[left]);
                totalWater += leftMax - height[left];
            } else {
                right--;
                rightMax = Math.max(rightMax, height[right]);
                totalWater += rightMax - height[right];
            }
        }

        return totalWater;
    }
}

/*

Time Complexity: O(N) — left and right converge across the array in a single pass.
Auxiliary Space Complexity: O(1) — uses only four integer state variables.

*/
