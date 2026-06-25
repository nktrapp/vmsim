package vmsim.api;

public record LookupStep(TableKind table, int rowIndex, long inputKey, long outputValue, String notePt) {
}
