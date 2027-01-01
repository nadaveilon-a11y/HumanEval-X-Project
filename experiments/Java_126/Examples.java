import java.util.*;

/** Prints the input, the expected answer and the actual answer. Each list has a number three times. */
public class Main {
    public static void main(String[] args) {
        List<List<Integer>> inputs = List.of(
                List.of(1, 2, 2, 2, 3, 4),
                // The same list with 1000 added to every number
                List.of(1001, 1002, 1002, 1002, 1003, 1004),
                List.of(128, 128, 128)
        );
        for (List<Integer> input : inputs) {
            System.out.println(input + "; false; " + new Solution().isSorted(input));
        }
    }
}
