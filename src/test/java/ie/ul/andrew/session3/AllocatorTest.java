package ie.ul.andrew.session3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AllocatorTest {

    /**
     * Memory map used by the Task 3.1 tests (holes in address order):
     *   hole 0: 0..99      (size 100)
     *   hole 1: 300..799   (size 500)
     *   hole 2: 1000..1199 (size 200)
     *   hole 3: 1400..1799 (size 400)
     * The gaps between them are allocated to other processes.
     */
    private Allocator fourHoles() {
        return new Allocator(List.of(
                new Hole(0, 100), new Hole(300, 500), new Hole(1000, 200), new Hole(1400, 400)));
    }

    // ---------- Task 3.1: allocate ----------

    @Test
    void firstFitAllocatesAtStartOfHoleAndShrinksIt() {
        Allocator memory = fourHoles();
        assertEquals(300, memory.allocate(350, Strategy.FIRST_FIT), "The block goes at the start of hole 1.");
        assertEquals(List.of(new Hole(0, 100), new Hole(650, 150), new Hole(1000, 200), new Hole(1400, 400)),
                memory.holes(), "The leftover 150 should stay in place, starting at 650.");
    }

    @Test
    void bestFitUsesTheSmallestHoleThatFits() {
        Allocator memory = fourHoles();
        assertEquals(1400, memory.allocate(350, Strategy.BEST_FIT));
        assertEquals(List.of(new Hole(0, 100), new Hole(300, 500), new Hole(1000, 200), new Hole(1750, 50)),
                memory.holes());
    }

    @Test
    void worstFitUsesTheLargestHole() {
        Allocator memory = fourHoles();
        assertEquals(300, memory.allocate(100, Strategy.WORST_FIT));
        assertEquals(List.of(new Hole(0, 100), new Hole(400, 400), new Hole(1000, 200), new Hole(1400, 400)),
                memory.holes());
    }

    @Test
    void exactFitRemovesTheHole() {
        Allocator memory = fourHoles();
        assertEquals(1000, memory.allocate(200, Strategy.BEST_FIT));
        assertEquals(List.of(new Hole(0, 100), new Hole(300, 500), new Hole(1400, 400)), memory.holes());
    }

    @Test
    void failedAllocationChangesNothing() {
        Allocator memory = fourHoles();
        assertEquals(-1, memory.allocate(600, Strategy.FIRST_FIT));
        assertEquals(fourHoles().holes(), memory.holes());
    }

    @Test
    void allocationsFromEmptyMemoryGoOneAfterAnother() {
        Allocator memory = new Allocator(1000);
        assertEquals(0, memory.allocate(100, Strategy.FIRST_FIT));
        assertEquals(100, memory.allocate(200, Strategy.FIRST_FIT));
        assertEquals(List.of(new Hole(300, 700)), memory.holes());
        assertEquals(700, memory.totalFree());
    }

    // ---------- Task 3.2: free and merge ----------

    /** Memory of 1000 with three blocks: a = 0..99, b = 100..199, c = 200..299, then one hole 300..999. */
    private Allocator threeBlocks() {
        Allocator memory = new Allocator(1000);
        memory.allocate(100, Strategy.FIRST_FIT);
        memory.allocate(100, Strategy.FIRST_FIT);
        memory.allocate(100, Strategy.FIRST_FIT);
        return memory;
    }

    @Test
    void freeWithNoFreeNeighboursAddsAHoleInAddressOrder() {
        Allocator memory = threeBlocks();
        memory.free(100);   // b: a and c are still allocated on either side
        assertEquals(List.of(new Hole(100, 100), new Hole(300, 700)), memory.holes());
    }

    @Test
    void freeMergesWithTheHoleAfter() {
        Allocator memory = threeBlocks();
        memory.free(200);   // c touches the big hole that starts at 300
        assertEquals(List.of(new Hole(200, 800)), memory.holes());
    }

    @Test
    void freeMergesWithTheHoleBefore() {
        Allocator memory = threeBlocks();
        memory.free(0);     // a: becomes hole 0..99
        memory.free(100);   // b: touches a's hole, but c is still allocated
        assertEquals(List.of(new Hole(0, 200), new Hole(300, 700)), memory.holes());
    }

    @Test
    void freeMergesWithHolesOnBothSides() {
        Allocator memory = threeBlocks();
        memory.free(0);
        memory.free(200);
        assertEquals(List.of(new Hole(0, 100), new Hole(200, 800)), memory.holes());
        memory.free(100);   // b joins all three holes into one
        assertEquals(List.of(new Hole(0, 1000)), memory.holes());
    }

    @Test
    void freeingEverythingInAnyOrderGivesOneHole() {
        Allocator memory = new Allocator(1000);
        int a = memory.allocate(120, Strategy.FIRST_FIT);
        int b = memory.allocate(300, Strategy.FIRST_FIT);
        int c = memory.allocate(80, Strategy.FIRST_FIT);
        int d = memory.allocate(250, Strategy.FIRST_FIT);
        memory.free(c);
        memory.free(a);
        memory.free(d);
        memory.free(b);
        assertEquals(List.of(new Hole(0, 1000)), memory.holes());
    }

    @Test
    void freedMemoryCanBeAllocatedAgain() {
        Allocator memory = threeBlocks();
        memory.free(100);
        assertEquals(100, memory.allocate(100, Strategy.FIRST_FIT), "The hole left by b fits exactly.");
        assertEquals(List.of(new Hole(300, 700)), memory.holes());
    }
}
