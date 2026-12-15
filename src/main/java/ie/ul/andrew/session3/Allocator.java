package ie.ul.andrew.session3;

import ie.ul.andrew.session2.AllocationStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Session 3: a variable-partition memory allocator (ch9 slides 19-20).
 *
 * The OS keeps two lists (slide 19): the free partitions ("holes") and the allocated partitions.
 * Holes are kept in memory-address order, lowest address first.
 */
public class Allocator {

    /** Free memory, in address order. */
    private final List<Hole> holes = new ArrayList<>();

    /** Allocated blocks: start address -> size. */
    private final Map<Integer, Integer> allocated = new HashMap<>();

    /** Your Session 2 code, used to choose which hole to allocate from. */
    private final AllocationStrategy chooser = new AllocationStrategy();

    /** Memory of the given size, all of it free: one big hole. */
    public Allocator(int memorySize) {
        holes.add(new Hole(0, memorySize));
    }

    /** Memory that starts with these holes (they must be in address order). Used by the tests. */
    public Allocator(List<Hole> initialHoles) {
        holes.addAll(initialHoles);
    }

    /**
     * Task 3.1: allocates {@code size} units using the given strategy.
     * @return the start address of the allocated block, or -1 if no hole is big enough.
     */
    public int allocate(int size, Strategy strategy) {
        int index = chooseHole(size, strategy);
        if (index == -1) {
            return -1;
        }
        Hole hole = holes.get(index);

        // TODO (Task 3.1): allocate the block at the START of the chosen hole.
        //  - If the hole is bigger than the request, replace it IN PLACE with the leftover hole
        //    (the leftover starts just after the new block and is smaller by `size`).
        //  - If the request fits exactly, remove the hole from the list.
        //  - Record the new block in `allocated` (start -> size) and return its start address.

        int start = hole.start();
        if (size == hole.size()) {
            holes.remove(index);
        } else {
            holes.set(index, new Hole(start + size, hole.size() - size));
        }
        allocated.put(start, size);
        return start;
    }

    /**
     * Frees the block that starts at {@code start}: its memory becomes a hole again.
     */
    public void free(int start) {
        Integer size = allocated.remove(start);
        if (size == null) {
            throw new IllegalArgumentException("No block is allocated at address " + start);
        }
        addHole(new Hole(start, size));
    }

    /**
     * Task 3.2: puts a freed block back into the hole list.
     * Slide 19: "Process exiting frees its partition, adjacent free partitions combined".
     */
    private void addHole(Hole freed) {
        // TODO (Task 3.2):
        //  1. Find where `freed` belongs so the list stays in address order, and insert it there.
        //  2. If the hole AFTER it starts where `freed` ends (freed.end() == next.start()),
        //     merge the two into one hole.
        //  3. If the hole BEFORE it ends where `freed` starts (previous.end() == freed.start()),
        //     merge those two as well.
        //  Hint: a Hole is immutable, so "merging" means replacing two holes with one new Hole.

        int index = 0;
        while (index < holes.size() && holes.get(index).start() < freed.start()) {
            index++;
        }
        holes.add(index, freed);

        // Merge right first so the freed block stays at the same index for the left check.
        mergeWithNext(index);
        if (index > 0) {
            mergeWithNext(index - 1);
        }
    }

    private void mergeWithNext(int index) {
        if (index + 1 >= holes.size()) {
            return;
        }
        Hole left = holes.get(index);
        Hole right = holes.get(index + 1);
        if (left.end() == right.start()) {
            holes.set(index, new Hole(left.start(), left.size() + right.size()));
            holes.remove(index + 1);
        }
    }

    /** Uses your Session 2 strategies to pick a hole. Returns its index, or -1. */
    private int chooseHole(int size, Strategy strategy) {
        List<Integer> sizes = new ArrayList<>();
        for (Hole h : holes) {
            sizes.add(h.size());
        }
        return switch (strategy) {
            case FIRST_FIT -> chooser.firstFit(sizes, size);
            case BEST_FIT -> chooser.bestFit(sizes, size);
            case WORST_FIT -> chooser.worstFit(sizes, size);
        };
    }

    /** The free holes, in address order (a copy: changing it does not change the allocator). */
    public List<Hole> holes() {
        return List.copyOf(holes);
    }

    /** Total free memory: the sizes of all holes added up. */
    public int totalFree() {
        int total = 0;
        for (Hole h : holes) {
            total += h.size();
        }
        return total;
    }

    /** Size of the largest hole: the biggest request that can succeed right now. */
    public int largestHole() {
        int largest = 0;
        for (Hole h : holes) {
            largest = Math.max(largest, h.size());
        }
        return largest;
    }

    /** The Session 2 strategy object, so Session 5 can read how many holes it examined. */
    public AllocationStrategy chooser() {
        return chooser;
    }
}
