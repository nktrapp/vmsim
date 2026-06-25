package vmsim.api;

import java.util.List;

public record ReferenceProgram(
        String name,
        String descriptionPt,
        SimulationConfig suggestedConfig,
        List<Access> accesses,
        String teachingNotePt) {
}
