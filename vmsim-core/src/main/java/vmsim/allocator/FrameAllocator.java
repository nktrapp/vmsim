package vmsim.allocator;

import java.util.OptionalInt;

public interface FrameAllocator {

    OptionalInt allocate();

    void free(int frame);

    boolean hasFree();

    int freeCount();

    int capacity();
}
