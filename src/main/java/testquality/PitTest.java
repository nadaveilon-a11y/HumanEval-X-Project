package testquality;

import org.junit.Test;

/** PIT can only run JUnit tests, so this one calls the main method that holds the real tests. */
public class PitTest {

    @Test
    public void runTests() throws Exception {
        // Main is compiled while our tool runs, so it has to be found by its name.
        Class.forName("Main").getMethod("main", String[].class).invoke(null, (Object) new String[0]);
    }
}
