package ie.ul.andrew.session1;

import java.util.HashMap;
import java.util.Map;

/**
 * Session 1, Task 1.2: a CPU shared by several processes.
 *
 * The CPU has ONE pair of base and limit registers. Each process's own base and limit are
 * kept by the kernel in its process control block (PCB). On a context switch the kernel loads
 * the next process's values into the registers, so every memory access is checked against the
 * process that is running now (slides 5-6, 12, 17-18).
 */
public class Cpu {

    /** What the kernel remembers about a process's memory. */
    public record Pcb(int base, int limit) {}

    private final MemoryManager mmu = new MemoryManager();
    private final Map<String, Pcb> processTable = new HashMap<>();

    // The base (relocation) and limit registers. They are private so that only the kernel's
    // contextSwitch method can load them: on real hardware those instructions are privileged.
    private int baseRegister;
    private int limitRegister;
    private String running;

    /** Kernel: creates a process whose memory starts at {@code base} and is {@code limit} long. */
    public void createProcess(String name, int base, int limit) {
        processTable.put(name, new Pcb(base, limit));
    }

    /** Kernel mode: switches the CPU to run the named process. */
    public void contextSwitch(String name) {
        Pcb pcb = processTable.get(name);
        if (pcb == null) {
            throw new IllegalArgumentException("No such process: " + name);
        }
        // TODO: load the process's base and limit from its PCB into the CPU's registers.

        running = name;
    }

    /**
     * User mode: the running process reads from a logical address.
     * @return the physical address that is read.
     * @throws MemoryManager.AddressOutOfRangeException if the address is outside the running process's memory.
     */
    public int access(int logicalAddress) throws MemoryManager.AddressOutOfRangeException {
        // TODO: translate the address with the MMU, using the CPU's current registers.

        return -1; // replace this line with your code
    }

    public String running() {
        return running;
    }
}
