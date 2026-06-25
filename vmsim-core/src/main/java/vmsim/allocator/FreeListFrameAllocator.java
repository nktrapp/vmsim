package vmsim.allocator;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.OptionalInt;

public final class FreeListFrameAllocator implements FrameAllocator {

    private final Deque<Integer> free = new ArrayDeque<>();
    private final int capacity;

    public FreeListFrameAllocator(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        for (int frame = 0; frame < capacity; frame++) {
            free.addLast(frame);
        }
    }

    @Override
    public OptionalInt allocate() {
        if (free.isEmpty()) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(free.pollFirst());
    }

    @Override
    public void free(int frame) {
        if (!free.contains(frame)) {
            free.addLast(frame);
        }
    }

    @Override
    public boolean hasFree() {
        return !free.isEmpty();
    }

    @Override
    public int freeCount() {
        return free.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
