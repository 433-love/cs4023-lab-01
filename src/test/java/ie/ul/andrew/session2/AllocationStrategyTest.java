package ie.ul.andrew.session2;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationStrategyTest {

    private final AllocationStrategy strategy = new AllocationStrategy();
    // Holes in address order: 100, 500, 200, 400, 600
    private final List<Integer> HOLES = Arrays.asList(100, 500, 200, 400, 600);
    private final int PROCESS_SIZE = 350; // Size to allocate

    @Test
    void firstFitShouldReturnFirstSuitableHole() {
        assertEquals(1, strategy.firstFit(HOLES, PROCESS_SIZE),
                "First Fit should select the first hole >= 350.");
    }

    @Test
    void bestFitShouldReturnSmallestSuitableHole() {
        assertEquals(3, strategy.bestFit(HOLES, PROCESS_SIZE),
                "Best Fit should select the hole of size 400.");
    }

    @Test
    void worstFitShouldReturnLargestSuitableHole() {
        assertEquals(4, strategy.worstFit(HOLES, PROCESS_SIZE),
                "Worst Fit should select the hole of size 600.");
    }

    @Test
    void exactFitShouldBeAccepted() {
        assertEquals(1, strategy.firstFit(HOLES, 500), "A hole exactly the right size fits (First Fit).");
        assertEquals(3, strategy.bestFit(HOLES, 400), "A hole exactly the right size is the best fit.");
    }

    @Test
    void allStrategiesShouldReturnNegativeOneWhenNoFitFound() {
        int tooLargeProcess = 700;
        assertEquals(-1, strategy.firstFit(HOLES, tooLargeProcess), "First Fit failed no-fit test.");
        assertEquals(-1, strategy.bestFit(HOLES, tooLargeProcess), "Best Fit failed no-fit test.");
        assertEquals(-1, strategy.worstFit(HOLES, tooLargeProcess), "Worst Fit failed no-fit test.");
    }
}
