package vmsim.app;

import javax.swing.SwingUtilities;
import vmsim.api.SimulationListener;
import vmsim.api.SimulationSnapshot;
import vmsim.api.StatsSnapshot;
import vmsim.api.StepEvent;

public final class EngineUiBridge implements SimulationListener {

    private final SimulatorView view;

    public EngineUiBridge(SimulatorView view) {
        this.view = view;
    }

    @Override
    public void onConfigured(SimulationSnapshot snapshot) {
        onEventDispatchThread(() -> view.applyConfigured(snapshot));
    }

    @Override
    public void onStep(StepEvent event) {
        onEventDispatchThread(() -> view.applyStep(event));
    }

    @Override
    public void onReset(SimulationSnapshot snapshot) {
        onEventDispatchThread(() -> view.applyReset(snapshot));
    }

    @Override
    public void onCompleted(StatsSnapshot finalStats) {
        onEventDispatchThread(() -> view.applyCompleted(finalStats));
    }

    @Override
    public void onMemoryChanged(SimulationSnapshot snapshot) {
        onEventDispatchThread(() -> view.applyMemoryChanged(snapshot));
    }

    private void onEventDispatchThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
