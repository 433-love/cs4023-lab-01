package ie.ul.andrew.session3;

/**
 * A block of free memory: it starts at {@code start} and is {@code size} units long,
 * so it covers addresses start .. start + size - 1.
 */
public record Hole(int start, int size) {

    /** The first address AFTER this hole. If another block starts here, the two touch. */
    public int end() {
        return start + size;
    }
}
