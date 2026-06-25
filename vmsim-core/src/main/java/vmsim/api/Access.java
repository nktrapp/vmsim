package vmsim.api;

public record Access(int processId, long virtualAddress, AccessType type, int stepIndex) {
}
