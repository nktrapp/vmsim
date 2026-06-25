package vmsim.api;

public record SimulationConfig(
        ReplacementPolicy policy,
        int frameCount,
        int pageSizeBytes,
        long seed) {
}
