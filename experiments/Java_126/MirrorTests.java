import java.util.*;

/** The dataset's inputs, mirrored: adding 1000 to every number must not change the answer. */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        int[][] inputs = {
                {5}, {1, 2, 3, 4, 5}, {1, 3, 2, 4, 5}, {1, 2, 3, 4, 5, 6}, {1, 2, 3, 4, 5, 6, 7},
                {1, 3, 2, 4, 5, 6, 7}, {}, {1}, {3, 2, 1}, {1, 2, 2, 2, 3, 4}, {1, 2, 3, 3, 3, 4},
                {1, 2, 2, 3, 3, 4}, {1, 2, 3, 4}
        };
        for (int[] input : inputs) {
            List<Integer> original = new ArrayList<>();
            List<Integer> larger = new ArrayList<>();
            for (int number : input) {
                original.add(number);
                larger.add(number + 1000);
            }
            if (s.isSorted(original) != s.isSorted(larger)) {
                throw new AssertionError();
            }
        }
    }
}
