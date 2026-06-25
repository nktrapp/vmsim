package vmsim.api;

public record StatsSnapshot(
        int accesses,
        int hits,
        int faults,
        int coldMisses,
        int capacityMisses,
        int blockedAccesses) {
}
