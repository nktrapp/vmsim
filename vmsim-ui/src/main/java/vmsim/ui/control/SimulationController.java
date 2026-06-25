package vmsim.ui.control;

import javax.swing.Timer;
import vmsim.api.MemorySimulator;
import vmsim.api.ReferenceProgram;
import vmsim.api.SimulationConfig;

public final class SimulationController {

    private final MemorySimulator simulator;
    private final Timer playTimer;
    private SimulationConfig config;
    private ReferenceProgram program;

    public SimulationController(MemorySimulator simulator) {
        this.simulator = simulator;
        this.playTimer = new Timer(1700, event -> advance());
    }

    public void load(ReferenceProgram program) {
        pause();
        this.program = program;
        this.config = program.suggestedConfig();
        simulator.configure(config, program);
    }

    public void reconfigure(SimulationConfig config) {
        if (program == null) {
            return;
        }
        pause();
        this.config = config;
        simulator.configure(config, program);
    }

    public void step() {
        if (simulator.hasNext()) {
            simulator.step();
        }
    }

    public void play() {
        if (!playTimer.isRunning()) {
            playTimer.start();
        }
    }

    public void pause() {
        playTimer.stop();
    }

    public void reset() {
        pause();
        simulator.reset();
    }

    public SimulationConfig config() {
        return config;
    }

    private void advance() {
        if (simulator.hasNext()) {
            simulator.step();
        } else {
            pause();
        }
    }
}
