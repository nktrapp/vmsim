package vmsim.api;

public record FaultResolution(
        int targetFrame,
        Integer victimFrame,
        PolicyHint policyHint) {
}
