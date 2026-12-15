package ie.ul.andrew.session1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MemoryManagerTest {

    private final MemoryManager manager = new MemoryManager();
    private final int BASE = 1000;
    private final int LIMIT = 500;

    @Test
    void validAddressShouldReturnCorrectPhysicalAddress() throws Exception {
        int logicalAddress = 100;
        int expectedPhysical = BASE + logicalAddress;
        int actualPhysical = manager.translate(logicalAddress, BASE, LIMIT);
        assertEquals(expectedPhysical, actualPhysical, "Physical address calculation is incorrect.");
    }

    @Test
    void lastAddressBeforeLimitShouldBeValid() throws Exception {
        assertEquals(1499, manager.translate(499, BASE, LIMIT), "Logical address 499 is the last legal one.");
    }

    @Test
    void addressEqualToLimitShouldThrowException() {
        assertThrows(MemoryManager.AddressOutOfRangeException.class,
                () -> manager.translate(500, BASE, LIMIT),
                "Logical address 500 is outside a 500-long space (legal addresses are 0..499).");
    }

    @Test
    void negativeAddressShouldThrowException() {
        assertThrows(MemoryManager.AddressOutOfRangeException.class,
                () -> manager.translate(-1, BASE, LIMIT),
                "A negative logical address is never valid.");
    }
}
