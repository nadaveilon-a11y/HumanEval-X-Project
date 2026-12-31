import java.util.*;

/**
 * The length of this overlap is a prime number, so the answer must be YES. The reference solution says NO:
 * the length is above the largest int, so its calculation overflows and gives a negative number.
 */
public class Main {
    public static void main(String[] args) {
        int start = Integer.MIN_VALUE;
        int end = 11;
        long length = (long) end - start;
        String expected = isPrime(length) ? "YES" : "NO";

        List<Integer> interval = List.of(start, end);
        if (!new Solution().intersection(interval, interval).equals(expected)) {
            throw new AssertionError();
        }
    }

    private static boolean isPrime(long number) {
        for (long i = 2; i * i <= number; i++) {
            if (number % i == 0) {
                return false;
            }
        }
        return true;
    }
}
