package vmsim.api;

public interface MemorySimulator {
    void configure(SimulationConfig config, ReferenceProgram program);

    void reset();

    boolean hasNext();

    void step();

    SimulationSnapshot snapshot();

    void addListener(SimulationListener listener);

    void removeListener(SimulationListener listener);
}
