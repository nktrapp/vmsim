package vmsim.model;

public record FrameAddress(int frame, int offset, int frameSize) implements PhysicalAddress {
    @Override
    public long absolute() {
        return (long) frame * frameSize + offset;
    }
}
