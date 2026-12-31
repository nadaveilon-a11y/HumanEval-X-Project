import java.util.*;

/** The dataset's inputs, mirrored: swapping the two intervals must not change the answer. */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        int[][] inputs = {
                {1, 2, 2, 3}, {-1, 1, 0, 4}, {-3, -1, -5, 5}, {-2, 2, -4, 0},
                {-11, 2, -1, -1}, {1, 2, 3, 5}, {1, 2, 1, 2}, {-2, -2, -3, -2}
        };
        for (int[] input : inputs) {
            List<Integer> interval1 = List.of(input[0], input[1]);
            List<Integer> interval2 = List.of(input[2], input[3]);
            if (!s.intersection(interval1, interval2).equals(s.intersection(interval2, interval1))) {
                throw new AssertionError();
            }
        }
    }
}
