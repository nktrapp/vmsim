package vmsim.api;

public record FrameView(
        int index,
        boolean free,
        int processId,
        long virtualUnit,
        String labelPt,
        boolean valid,
        boolean referenced,
        boolean victim,
        boolean justLoaded,
        boolean justEvicted,
        long lastUsedTick,
        int freq,
        int fifoRank) {
}
