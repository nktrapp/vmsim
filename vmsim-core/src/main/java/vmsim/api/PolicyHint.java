package vmsim.api;

import java.util.Map;

public record PolicyHint(
        ReplacementPolicy policy,
        int victimFrame,
        Map<Integer, String> perFrameMetric,
        NruSweepView nruSweep) {
}
