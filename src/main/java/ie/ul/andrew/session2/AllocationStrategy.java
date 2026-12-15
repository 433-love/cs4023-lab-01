package ie.ul.andrew.session2;

import java.util.List;

/**
 * Session 2: choosing a hole (ch9 slide 20).
 *
 * Each method gets the sizes of the free holes, in memory-address order (lowest address first),
 * and returns the INDEX of the hole to use, or -1 if no hole is big enough.
 *
 * Session 5 (Wednesday) comes back to this file to measure how much searching each strategy does.
 */
public class AllocationStrategy {

    /** Session 5: how many holes the strategies have looked at since the last reset. */
    private int examined = 0;

    /**
     * **First Fit:** Allocates the first hole that is large enough.
     */
    public int firstFit(List<Integer> memoryHoles, int processSize) {
        for (int i = 0; i < memoryHoles.size(); i++) {
            if (memoryHoles.get(i) >= processSize) {
                return i;
            }
        }
        return -1;
    }

    /**
     * **Best Fit:** Allocates the smallest hole that is large enough (smallest leftover hole).
     */
    public int bestFit(List<Integer> memoryHoles, int processSize) {
        int bestFitIndex = -1;

        for (int i = 0; i < memoryHoles.size(); i++) {
            int size = memoryHoles.get(i);
            if (size < processSize) {
                continue;
            }
            if (bestFitIndex == -1 || size < memoryHoles.get(bestFitIndex)) {
                bestFitIndex = i;
            }
        }

        return bestFitIndex;
    }

    /**
     * **Worst Fit:** Allocates the largest hole, if it is large enough (largest leftover hole).
     */
    public int worstFit(List<Integer> memoryHoles, int processSize) {
        int worstFitIndex = -1;

        for (int i = 0; i < memoryHoles.size(); i++) {
            int size = memoryHoles.get(i);
            if (size < processSize) {
                continue;
            }
            if (worstFitIndex == -1 || size > memoryHoles.get(worstFitIndex)) {
                worstFitIndex = i;
            }
        }

        return worstFitIndex;
    }

    // ------------------------------------------------------------------
    // SESSION 5 (Wednesday): leave this part until then.
    // ------------------------------------------------------------------

    /**
     * **Best Fit on a size-sorted list:** the holes are sorted by size, smallest first,
     * so the first hole that is big enough is also the best fit (slide 20: "unless ordered by size").
     * Count every hole you look at, like the other strategies.
     */
    public int bestFitSorted(List<Integer> holesBySize, int processSize) {
        // TODO (Session 5)
        return -1;
    }

    /** Number of holes looked at since the last reset. */
    public int examined() {
        return examined;
    }

    public void resetExamined() {
        examined = 0;
    }
}
