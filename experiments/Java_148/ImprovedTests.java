import java.util.*;

/** The dataset's tests, followed by the cases that we added. */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        List<Boolean> correct = Arrays.asList(
                s.bf("Jupiter", "Neptune").equals(Arrays.asList("Saturn", "Uranus")),
                s.bf("Earth", "Mercury").equals(List.of("Venus")),
                s.bf("Mercury", "Uranus").equals(Arrays.asList("Venus", "Earth", "Mars", "Jupiter", "Saturn")),
                s.bf("Neptune", "Venus").equals(Arrays.asList("Earth", "Mars", "Jupiter", "Saturn", "Uranus")),
                s.bf("Earth", "Earth").equals(List.of()),
                s.bf("Mars", "Earth").equals(List.of()),
                s.bf("Jupiter", "Makemake").equals(List.of()),

                // Added by us
                // The first name is not a planet
                s.bf("Pluto", "Earth").equals(List.of()),
                // The first and the last planet
                s.bf("Mercury", "Neptune").equals(Arrays.asList("Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus")),
                // An empty name
                s.bf("", "Mars").equals(List.of())
        );
        if (correct.contains(false)) {
            throw new AssertionError();
        }
    }
}
