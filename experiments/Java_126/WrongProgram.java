import java.util.*;

/** Bug: the second loop stops one step early, so it accepts [1, 2, 2, 2]. */
class Solution {
    public boolean isSorted(List<Integer> lst) {
        for (int i = 0; i < lst.size() - 1; i++) {
            if (lst.get(i) > lst.get(i + 1)) {
                return false;
            }
        }
        for (int i = 0; i < lst.size() - 3; i++) {
            if (lst.get(i).equals(lst.get(i + 1)) && lst.get(i).equals(lst.get(i + 2))) {
                return false;
            }
        }
        return true;
    }
}
