import java.util.*;

/** Prints the input, the expected answer and the actual answer, or the name of the exception. */
public class Main {
    public static void main(String[] args) {
        List<Integer> input = List.of(1, 2, 2);
        String actual;
        try {
            actual = String.valueOf(new Solution().isSorted(input));
        } catch (RuntimeException e) {
            actual = e.getClass().getSimpleName();
        }
        System.out.println(input + "; true; " + actual);
    }
}
