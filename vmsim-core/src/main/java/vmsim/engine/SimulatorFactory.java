package vmsim.engine;

import vmsim.api.MemorySimulator;

public final class SimulatorFactory {

    private SimulatorFactory() {
    }

    public static MemorySimulator create() {
        return new VmSimulator();
    }
}
