package vmsim.api;

public record PageTableRow(
        int pageNumber,
        boolean valid,
        int frame,
        boolean referenced,
        Protection protection,
        long lastUsedTick,
        int freq) {
}
