import java.util.*;

/** Bug: checks only the second name, so for Pluto and Earth it returns Mercury and Venus. */
class Solution {
    public List<String> bf(String planet1, String planet2) {
        List<String> planets = List.of(
                "Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune");
        // indexOf returns -1 if the name is not in the list.
        int first = planets.indexOf(planet1);
        int second = planets.indexOf(planet2);
        if (second == -1 || first == second) {
            return List.of();
        }
        return planets.subList(Math.min(first, second) + 1, Math.max(first, second));
    }
}
