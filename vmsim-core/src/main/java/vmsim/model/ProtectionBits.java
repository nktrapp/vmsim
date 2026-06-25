package vmsim.model;

public record ProtectionBits(boolean read, boolean write) {
    public boolean permits(AccessType type) {
        return switch (type) {
            case READ -> read;
            case WRITE -> write;
        };
    }
}
