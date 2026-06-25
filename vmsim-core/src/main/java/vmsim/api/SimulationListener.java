package vmsim.api;

public interface SimulationListener {
    void onConfigured(SimulationSnapshot snapshot);

    void onStep(StepEvent event);

    void onReset(SimulationSnapshot snapshot);

    void onCompleted(StatsSnapshot stats);

    default void onMemoryChanged(SimulationSnapshot snapshot) {
    }
}
