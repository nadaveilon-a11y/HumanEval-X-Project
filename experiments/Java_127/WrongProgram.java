import java.util.*;

/** Bug: never checks for primes, so it says YES to every length from 2, such as 4. */
class Solution {
    public String intersection(List<Integer> interval1, List<Integer> interval2) {
        int start = Math.max(interval1.get(0), interval2.get(0));
        int end = Math.min(interval1.get(1), interval2.get(1));
        int length = end - start;
        return length >= 2 ? "YES" : "NO";
    }
}
