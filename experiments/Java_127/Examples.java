import java.util.*;

/** Prints the input, the expected answer and the actual answer. */
public class Main {
    public static void main(String[] args) {
        // The length of the overlap is 2147483659, a prime number above the largest int.
        List<Integer> interval = List.of(Integer.MIN_VALUE, 11);
        String actual = new Solution().intersection(interval, interval);
        System.out.println(interval + " " + interval + "; YES; " + actual);
    }
}
