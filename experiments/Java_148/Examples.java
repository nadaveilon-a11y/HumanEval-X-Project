/** Prints the input, the expected answer and the actual answer. */
public class Main {
    public static void main(String[] args) {
        // Pluto is not a planet, so the answer must be empty.
        System.out.println("Pluto, Earth; []; " + new Solution().bf("Pluto", "Earth"));
    }
}
