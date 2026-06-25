package vmsim.app;

import vmsim.api.SimulationSnapshot;
import vmsim.api.StatsSnapshot;
import vmsim.api.StepEvent;

public interface SimulatorView {

    void applyConfigured(SimulationSnapshot snapshot);

    void applyStep(StepEvent event);

    void applyReset(SimulationSnapshot snapshot);

    void applyCompleted(StatsSnapshot finalStats);

    void applyMemoryChanged(SimulationSnapshot snapshot);
}
