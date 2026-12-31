import java.util.*;

/** The dataset's inputs, mirrored: swapping the two planets must not change the answer. */
public class Main {
    public static void main(String[] args) {
        Solution s = new Solution();
        String[][] inputs = {
                {"Jupiter", "Neptune"}, {"Earth", "Mercury"}, {"Mercury", "Uranus"}, {"Neptune", "Venus"},
                {"Earth", "Earth"}, {"Mars", "Earth"}, {"Jupiter", "Makemake"}
        };
        for (String[] input : inputs) {
            if (!s.bf(input[0], input[1]).equals(s.bf(input[1], input[0]))) {
                throw new AssertionError();
            }
        }
    }
}
