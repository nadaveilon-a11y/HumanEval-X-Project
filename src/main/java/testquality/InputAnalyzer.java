package testquality;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/** Finds out which kinds of input the tests use. We chose most categories by reading the prompts. */
public class InputAnalyzer {

    private static final List<String> PLANETS = List.of(
            "Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune");

    /** Records every input by adding a print statement to the start of the reference solution. */
    public static List<String> recordInputs(Problem problem, String tests, Path folder) throws Exception {
        String input = switch (problem.task_id()) {
            case "Java/148" -> "planet1 + \", \" + planet2";
            case "Java/126" -> "lst";
            case "Java/127" -> "interval1 + \" \" + interval2";
            default -> throw new IllegalArgumentException("Unknown problem");
        };
        String solution = problem.prompt() + "System.out.println(" + input + ");\n" + problem.canonical_solution();
        JavaRunner.compile(solution, tests, folder);
        if (!JavaRunner.testsPass(folder)) {
            throw new IllegalStateException("The tests failed while recording inputs in " + folder);
        }
        return Files.readAllLines(folder.resolve("output.txt"));
    }

    /** Each category has a name and a rule that says whether an input belongs to it. */
    public static Map<String, Predicate<String>> categories(String taskId) {
        Map<String, Predicate<String>> categories = new TreeMap<>();
        switch (taskId) {
            // Inputs look like "Jupiter, Neptune"
            case "Java/148" -> {
                categories.put("normal: planets in between", input -> distance(input) > 1);
                categories.put("boundary: neighboring planets", input -> distance(input) == 1);
                categories.put("boundary: same planet", input -> distance(input) == 0);
                categories.put("boundary: first and last planet", input -> distance(input) == PLANETS.size() - 1);
                categories.put("empty: empty name", input -> input.startsWith(", ") || input.endsWith(", "));
                categories.put("invalid: first name is not a planet", input ->
                        !PLANETS.contains(names(input)[0]));
                categories.put("invalid: second name is not a planet", input ->
                        !PLANETS.contains(names(input)[1]));
            }
            // Inputs look like "[1, 2, 2]". The prompt rules out negative numbers, so nothing is invalid.
            case "Java/126" -> {
                categories.put("normal: several items", input -> numbers(input).length > 1);
                categories.put("boundary: single item", input -> numbers(input).length == 1);
                categories.put("boundary: repeated number at the end", input -> endsWithRepeat(numbers(input)));
                categories.put("empty: no items", input -> input.equals("[]"));
                categories.put("large: number above 127", input -> hasLargeNumber(numbers(input)));
            }
            // Inputs look like "[1, 2] [2, 3]". The prompt rules out a start after the end, so nothing is invalid.
            case "Java/127" -> {
                categories.put("normal: length is a prime above 2", input ->
                        overlap(input) > 2 && isPrime(overlap(input)));
                categories.put("normal: length is even and not a prime", input ->
                        overlap(input) > 2 && overlap(input) % 2 == 0);
                categories.put("normal: length is odd and not a prime", input ->
                        overlap(input) > 2 && overlap(input) % 2 == 1 && !isPrime(overlap(input)));
                categories.put("boundary: length 2 (smallest prime)", input -> overlap(input) == 2);
                categories.put("boundary: length 1", input -> overlap(input) == 1);
                categories.put("boundary: length 0 (one shared point)", input -> overlap(input) == 0);
                categories.put("empty: no overlap", input -> overlap(input) < 0);
                categories.put("large: length above 100", input -> overlap(input) > 100);
            }
            default -> throw new IllegalArgumentException("Unknown problem");
        }
        return categories;
    }

    /** Turns "[1, 2, 2]" into the array {1, 2, 2}. */
    private static int[] numbers(String input) {
        String inside = input.substring(1, input.length() - 1);
        if (inside.isEmpty()) {
            return new int[0];
        }
        String[] parts = inside.split(", ");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            numbers[i] = Integer.parseInt(parts[i]);
        }
        return numbers;
    }

    /** Turns "Jupiter, Neptune" into two names. The -1 keeps an empty name at the end. */
    private static String[] names(String input) {
        return input.split(", ", -1);
    }

    /** Returns how many steps apart the two planets are, or -1 if one of the names is not a planet. */
    private static int distance(String input) {
        int first = PLANETS.indexOf(names(input)[0]);
        int second = PLANETS.indexOf(names(input)[1]);
        return first == -1 || second == -1 ? -1 : Math.abs(first - second);
    }

    /** Returns the length of the overlap of two intervals. It is negative if they do not meet. */
    private static long overlap(String input) {
        // "[1, 2] [2, 3]" becomes "[1, 2, 2, 3]"
        int[] ends = numbers(input.replace("] [", ", "));
        // The length can be above the largest int, so calculate it with long.
        return (long) Math.min(ends[1], ends[3]) - Math.max(ends[0], ends[2]);
    }

    private static boolean isPrime(long number) {
        for (long i = 2; i * i <= number; i++) {
            if (number % i == 0) {
                return false;
            }
        }
        return number > 1;
    }

    private static boolean endsWithRepeat(int[] numbers) {
        return numbers.length > 1 && numbers[numbers.length - 1] == numbers[numbers.length - 2];
    }

    /** Java reuses Integer objects only up to 127, so comparing them with == can fail above it. */
    private static boolean hasLargeNumber(int[] numbers) {
        for (int number : numbers) {
            if (number > 127) {
                return true;
            }
        }
        return false;
    }
}
