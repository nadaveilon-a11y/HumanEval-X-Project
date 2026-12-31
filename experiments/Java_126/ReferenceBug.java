import java.util.*;

/**
 * The same number three times must give false. The reference solution gives true here, because it
 * compares Integer objects with ==, which is only reliable for values from -128 to 127.
 */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        if (s.isSorted(List.of(128, 128, 128))) {
            throw new AssertionError();
        }
    }
}
