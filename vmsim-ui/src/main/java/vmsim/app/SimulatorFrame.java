package vmsim.app;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import vmsim.api.MemorySimulator;
import vmsim.api.MemorySnapshot;
import vmsim.api.SimulationSnapshot;
import vmsim.api.StatsSnapshot;
import vmsim.api.StepEvent;
import vmsim.api.TableSnapshot;
import vmsim.engine.SimulatorFactory;
import vmsim.ui.control.ControlBar;
import vmsim.ui.control.SimulationController;
import vmsim.ui.memory.FrameGridPanel;
import vmsim.ui.stats.StatsDashboardPanel;
import vmsim.ui.tables.PageTableView;
import vmsim.ui.timeline.EventLogPanel;
import vmsim.ui.timeline.ReferenceTimelinePanel;
import vmsim.ui.translation.AddressTranslationPanel;
import vmsim.workload.ScenarioFactory;

public final class SimulatorFrame extends JFrame implements SimulatorView {

    private final FrameGridPanel frameGrid = new FrameGridPanel();
    private final PageTableView pageTable = new PageTableView();
    private final StatsDashboardPanel stats = new StatsDashboardPanel();
    private final EventLogPanel log = new EventLogPanel();
    private final ReferenceTimelinePanel timeline = new ReferenceTimelinePanel();
    private final AddressTranslationPanel translation = new AddressTranslationPanel();

    public SimulatorFrame() {
        super("VMSim — Simulador de Memória Virtual");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        frameGrid.setMinimumSize(new Dimension(520, 260));
        pageTable.setMinimumSize(new Dimension(280, 170));
        log.setMinimumSize(new Dimension(520, 120));
        timeline.setMinimumSize(new Dimension(520, 58));
        translation.setMinimumSize(new Dimension(520, 140));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.add(stats, BorderLayout.NORTH);
        sidebar.add(pageTable, BorderLayout.CENTER);
        sidebar.setMinimumSize(new Dimension(300, 300));
        sidebar.setPreferredSize(new Dimension(380, 0));

        JPanel stage = new JPanel(new BorderLayout());
        stage.add(translation, BorderLayout.NORTH);
        stage.add(frameGrid, BorderLayout.CENTER);
        stage.setMinimumSize(new Dimension(560, 360));

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, stage, sidebar);
        mainSplit.setResizeWeight(0.72);
        mainSplit.setContinuousLayout(true);
        mainSplit.setOneTouchExpandable(true);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(timeline, BorderLayout.NORTH);
        bottom.add(log, BorderLayout.CENTER);
        bottom.setMinimumSize(new Dimension(860, 170));

        JSplitPane contentSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mainSplit, bottom);
        contentSplit.setResizeWeight(0.76);
        contentSplit.setContinuousLayout(true);
        contentSplit.setOneTouchExpandable(true);

        add(contentSplit, BorderLayout.CENTER);

        MemorySimulator simulator = SimulatorFactory.create();
        simulator.addListener(new EngineUiBridge(this));
        SimulationController controller = new SimulationController(simulator);
        ControlBar controlBar = new ControlBar(controller, ScenarioFactory.all());
        add(controlBar, BorderLayout.NORTH);

        setMinimumSize(new Dimension(980, 640));
        setPreferredSize(new Dimension(1280, 820));
        pack();
        mainSplit.setDividerLocation(0.72);
        contentSplit.setDividerLocation(0.76);
        setLocationRelativeTo(null);
    }

    @Override
    public void applyConfigured(SimulationSnapshot snapshot) {
        renderSnapshot(snapshot);
        translation.clear();
        log.clear();
        timeline.configure(snapshot);
    }

    @Override
    public void applyReset(SimulationSnapshot snapshot) {
        renderSnapshot(snapshot);
        translation.clear();
        log.clear();
        timeline.configure(snapshot);
    }

    @Override
    public void applyStep(StepEvent event) {
        renderMemoryAndTables(event.memory(), event.tables());
        translation.update(event);
        stats.update(event.stats());
        log.append(event);
        timeline.step(event);
    }

    @Override
    public void applyCompleted(StatsSnapshot finalStats) {
        stats.update(finalStats);
    }

    @Override
    public void applyMemoryChanged(SimulationSnapshot snapshot) {
        renderSnapshot(snapshot);
        log.appendLine("— memória reorganizada —");
    }

    private void renderSnapshot(SimulationSnapshot snapshot) {
        renderMemoryAndTables(snapshot.memory(), snapshot.tables());
        stats.update(snapshot.stats());
    }

    private void renderMemoryAndTables(MemorySnapshot memory, TableSnapshot tables) {
        frameGrid.update(memory);
        pageTable.update(tables);
    }
}
