package vmsim.api;

public record SimulationSnapshot(
        SimulationConfig config,
        MemorySnapshot memory,
        TableSnapshot tables,
        StatsSnapshot stats,
        ReferenceProgram program,
        int cursor) {
}
