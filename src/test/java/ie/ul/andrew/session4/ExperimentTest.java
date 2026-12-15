package ie.ul.andrew.session4;

import ie.ul.andrew.session3.Strategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ie.ul.andrew.session4.Experiment.Request.allocate;
import static ie.ul.andrew.session4.Experiment.Request.free;
import static org.junit.jupiter.api.Assertions.*;

public class ExperimentTest {

    /**
     * Memory of 300. P1, P2 and P3 take 100 each, then P1 and P3 exit:
     *   [ free 100 ][ P2 100 ][ free 100 ]
     * P4 asks for 150: there are 200 units free in total, but no single hole of 150.
     * P5 asks for 250: that fails too, but here there isn't even enough free memory in total.
     */
    private final List<Experiment.Request> workload = List.of(
            allocate("P1", 100), allocate("P2", 100), allocate("P3", 100),
            free("P1"), free("P3"),
            allocate("P4", 150),
            allocate("P5", 250));

    @Test
    void countsFailuresWhenEnoughMemoryIsFreeButNotInOnePiece() {
        for (Strategy s : Strategy.values()) {
            Experiment.Result r = Experiment.run(s, 300, workload);
            assertEquals(5, r.requests(), s + ": five allocation requests");
            assertEquals(2, r.failed(), s + ": P4 and P5 should both fail");
            assertEquals(1, r.failedButEnoughFree(),
                    s + ": only P4 failed while there was enough free memory in total");
        }
    }
}
