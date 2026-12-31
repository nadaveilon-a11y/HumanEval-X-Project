import java.util.*;

/** The dataset's tests, followed by the cases that we added. */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        List<Boolean> correct = Arrays.asList(
                Objects.equals(s.intersection(Arrays.asList(1, 2), Arrays.asList(2, 3)), "NO" ),
                Objects.equals(s.intersection(Arrays.asList(-1, 1), Arrays.asList(0, 4)), "NO" ),
                Objects.equals(s.intersection(Arrays.asList(-3, -1), Arrays.asList(-5, 5)), "YES" ),
                Objects.equals(s.intersection(Arrays.asList(-2, 2), Arrays.asList(-4, 0)), "YES" ),
                Objects.equals(s.intersection(Arrays.asList(-11, 2), Arrays.asList(-1, -1)), "NO" ),
                Objects.equals(s.intersection(Arrays.asList(1, 2), Arrays.asList(3, 5)), "NO" ),
                Objects.equals(s.intersection(Arrays.asList(1, 2), Arrays.asList(1, 2)), "NO" ),
                Objects.equals(s.intersection(Arrays.asList(-2, -2), Arrays.asList(-3, -2)), "NO" ),

                // Added by us
                // Overlap of length 3, a prime
                Objects.equals(s.intersection(Arrays.asList(0, 3), Arrays.asList(-2, 8)), "YES" ),
                // Length 4, an even number that is not a prime
                Objects.equals(s.intersection(Arrays.asList(1, 5), Arrays.asList(0, 6)), "NO" ),
                // Length 9, an odd number that is not a prime
                Objects.equals(s.intersection(Arrays.asList(-4, 5), Arrays.asList(-9, 7)), "NO" ),
                // Length 101, a large prime
                Objects.equals(s.intersection(Arrays.asList(0, 150), Arrays.asList(-20, 101)), "YES" )
        );
        if (correct.contains(false)) {
            throw new AssertionError();
        }
    }
}
