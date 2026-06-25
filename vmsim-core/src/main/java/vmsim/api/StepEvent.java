package vmsim.api;

public record StepEvent(
        Access access,
        AddressTranslation translation,
        AccessOutcome outcome,
        FaultResolution resolution,
        MemorySnapshot memory,
        TableSnapshot tables,
        StatsSnapshot stats) {
}
