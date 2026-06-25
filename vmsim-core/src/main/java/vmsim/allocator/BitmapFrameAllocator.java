package vmsim.allocator;

import java.util.BitSet;
import java.util.OptionalInt;

public final class BitmapFrameAllocator implements FrameAllocator {

    private final BitSet used;
    private final int capacity;

    public BitmapFrameAllocator(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.used = new BitSet(capacity);
    }

    @Override
    public OptionalInt allocate() {
        int frame = used.nextClearBit(0);
        if (frame >= capacity) {
            return OptionalInt.empty();
        }
        used.set(frame);
        return OptionalInt.of(frame);
    }

    @Override
    public void free(int frame) {
        used.clear(frame);
    }

    @Override
    public boolean hasFree() {
        return used.cardinality() < capacity;
    }

    @Override
    public int freeCount() {
        return capacity - used.cardinality();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
