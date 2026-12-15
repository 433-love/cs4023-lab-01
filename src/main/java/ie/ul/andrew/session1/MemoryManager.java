package ie.ul.andrew.session1;

/**
 * Session 1, Task 1.1: the memory-management unit (MMU) check from ch9 slides 5-6 and 17-18.
 */
public class MemoryManager {

    /**
     * Translates a logical address to a physical address using the base and limit registers.
     * @param logicalAddress The address requested by the process.
     * @param baseRegister The starting physical address of the process's memory.
     * @param limitRegister The size of the process's memory: every legal logical address is less than this.
     * @return The corresponding physical address if the logical address is valid.
     * @throws AddressOutOfRangeException if the address is invalid (the hardware traps to the OS).
     */
    public int translate(int logicalAddress, int baseRegister, int limitRegister)
            throws AddressOutOfRangeException {

        if (logicalAddress < 0 || logicalAddress >= limitRegister) {
            throw new AddressOutOfRangeException(
                    "Logical address " + logicalAddress + " is outside [0, " + limitRegister + ")");
        }

        return baseRegister + logicalAddress;
    }

    /** Thrown when a process touches memory outside its own space: the "trap" on slide 6. */
    public static class AddressOutOfRangeException extends Exception {
        public AddressOutOfRangeException(String message) {
            super(message);
        }
    }
}
