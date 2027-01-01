package testquality;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Checks that inputs are put in the right categories. */
public class InputAnalyzerTest {

    private static boolean belongs(String taskId, String category, String input) {
        return InputAnalyzer.categories(taskId).get(category).test(input);
    }

    @Test
    public void wrongPlanetNames() {
        String first = "invalid: first name is not a planet";
        String second = "invalid: second name is not a planet";
        assertTrue(belongs("Java/148", first, "Pluto, Earth"));
        assertFalse(belongs("Java/148", second, "Pluto, Earth"));
        assertTrue(belongs("Java/148", second, "Earth, "));
    }

    @Test
    public void repeatedNumberAtTheEnd() {
        String category = "boundary: repeated number at the end";
        assertTrue(belongs("Java/126", category, "[1, 2, 2]"));
        assertFalse(belongs("Java/126", category, "[1, 2, 2, 3]"));
        assertFalse(belongs("Java/126", category, "[5]"));
    }

    @Test
    public void largeNumbersStartAbove127() {
        String category = "large: number above 127";
        assertFalse(belongs("Java/126", category, "[1, 127]"));
        assertTrue(belongs("Java/126", category, "[1, 128]"));
    }

    @Test
    public void lengthOfTheOverlap() {
        String prime = "normal: length is a prime above 2";
        String odd = "normal: length is odd and not a prime";
        assertTrue(belongs("Java/127", prime, "[0, 3] [-2, 8]"));
        assertFalse(belongs("Java/127", prime, "[-4, 5] [-9, 7]"));
        assertTrue(belongs("Java/127", odd, "[-4, 5] [-9, 7]"));
        assertTrue(belongs("Java/127", "empty: no overlap", "[1, 2] [3, 5]"));
    }

    @Test
    public void overlapLongerThanTheLargestInt() {
        String input = "[-2147483648, 11] [-2147483648, 11]";
        assertTrue(belongs("Java/127", "large: length above 100", input));
        assertTrue(belongs("Java/127", "normal: length is a prime above 2", input));
        assertFalse(belongs("Java/127", "empty: no overlap", input));
    }
}
