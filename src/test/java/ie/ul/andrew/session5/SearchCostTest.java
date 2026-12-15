package ie.ul.andrew.session5;

import ie.ul.andrew.session2.AllocationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Session 5: how many holes does each strategy look at? */
public class SearchCostTest {

    private final AllocationStrategy strategy = new AllocationStrategy();
    private final List<Integer> HOLES = Arrays.asList(100, 500, 200, 400, 600);          // address order
    private final List<Integer> HOLES_BY_SIZE = Arrays.asList(100, 200, 400, 500, 600);  // size order

    @BeforeEach
    void reset() {
        strategy.resetExamined();
    }

    @Test
    void firstFitStopsAtTheFirstHoleThatFits() {
        strategy.firstFit(HOLES, 350);
        assertEquals(2, strategy.examined(), "First Fit looks at 100, then 500, and stops.");
    }

    @Test
    void bestFitLooksAtEveryHole() {
        strategy.bestFit(HOLES, 350);
        assertEquals(5, strategy.examined(), "Best Fit must search the entire list (slide 20).");
    }

    @Test
    void worstFitLooksAtEveryHole() {
        strategy.worstFit(HOLES, 350);
        assertEquals(5, strategy.examined(), "Worst Fit must also search the entire list (slide 20).");
    }

    @Test
    void sortedBestFitStopsEarly() {
        assertEquals(2, strategy.bestFitSorted(HOLES_BY_SIZE, 350), "400 is the smallest hole >= 350.");
        assertEquals(3, strategy.examined(), "On a size-sorted list Best Fit can stop at 400.");
    }

    @Test
    void sortedBestFitWithNoFitLooksAtEveryHole() {
        assertEquals(-1, strategy.bestFitSorted(HOLES_BY_SIZE, 700));
        assertEquals(5, strategy.examined());
    }

    @Test
    void countsAddUpUntilReset() {
        strategy.firstFit(HOLES, 350);   // 2
        strategy.worstFit(HOLES, 350);   // 5
        assertEquals(7, strategy.examined());
        strategy.resetExamined();
        assertEquals(0, strategy.examined());
    }
}
