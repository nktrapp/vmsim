package vmsim.model;

public record MemoryReference(ProcessId process, VirtualAddress address, AccessType type) {
}
