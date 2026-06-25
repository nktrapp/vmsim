package vmsim.model;

public record AbsoluteAddress(long base, int offset) implements PhysicalAddress {
    @Override
    public long absolute() {
        return base + offset;
    }
}
