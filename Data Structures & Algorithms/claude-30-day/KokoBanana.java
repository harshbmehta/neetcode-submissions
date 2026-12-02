public class KokoBanana {
    public static int minEatingSpeed(int[] piles, int h) {
        int maxPile = 0;
        for (int pile : piles) {
            maxPile = Math.max(maxPile, pile);
        }

        int left = 1;
        int right = maxPile;

        while (left < right) {
            int mid = left + (right - left) / 2;
            long totHr = 0;

            for (int pile : piles) {
                totHr += Math.ceil((double)pile / mid);
                if (totHr > h) {
                    break; // Early exit optimization
                }
            }

            if (totHr <= h) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }

        return left;
    }
}
