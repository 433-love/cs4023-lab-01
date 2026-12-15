package ie.ul.andrew.session1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CpuTest {

    private Cpu cpu;

    @BeforeEach
    void createTwoProcesses() {
        cpu = new Cpu();
        cpu.createProcess("A", 1000, 500);  // A owns physical 1000..1499
        cpu.createProcess("B", 3000, 200);  // B owns physical 3000..3199
    }

    @Test
    void eachProcessSeesItsOwnMemory() throws Exception {
        cpu.contextSwitch("A");
        assertEquals(1100, cpu.access(100), "Logical 100 in A should be physical 1000 + 100.");
        cpu.contextSwitch("B");
        assertEquals(3100, cpu.access(100), "The same logical address in B should be physical 3000 + 100.");
    }

    @Test
    void limitFollowsTheRunningProcess() throws Exception {
        cpu.contextSwitch("A");
        assertEquals(1300, cpu.access(300), "Logical 300 is legal for A (limit 500).");
        cpu.contextSwitch("B");
        assertThrows(MemoryManager.AddressOutOfRangeException.class, () -> cpu.access(300),
                "Logical 300 is illegal for B (limit 200).");
    }

    @Test
    void switchingBackRestoresTheRegisters() throws Exception {
        cpu.contextSwitch("A");
        cpu.contextSwitch("B");
        cpu.contextSwitch("A");
        assertEquals(1499, cpu.access(499), "After switching back, A's base and limit should apply again.");
        assertThrows(MemoryManager.AddressOutOfRangeException.class, () -> cpu.access(500));
    }

    @Test
    void aProcessCannotReachAnotherProcessesMemory() {
        cpu.contextSwitch("A");
        // Physical 3000 belongs to B. From A that would be logical 2000, which is past A's limit.
        assertThrows(MemoryManager.AddressOutOfRangeException.class, () -> cpu.access(2000));
    }
}
