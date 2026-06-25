package vmsim.ui.control;

import java.awt.Component;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JToolBar;
import vmsim.api.ReferenceProgram;
import vmsim.api.ReplacementPolicy;
import vmsim.api.SimulationConfig;
import vmsim.workload.ReferenceStringParser;

public final class ControlBar extends JToolBar {

    private final SimulationController controller;
    private final JComboBox<ReferenceProgram> scenarioBox;
    private final JComboBox<ReplacementPolicy> policyBox;
    private final JComboBox<Integer> framesBox;
    private boolean adjusting;

    public ControlBar(SimulationController controller, List<ReferenceProgram> scenarios) {
        this.controller = controller;
        setFloatable(false);

        scenarioBox = new JComboBox<>(scenarios.toArray(new ReferenceProgram[0]));
        scenarioBox.setRenderer(scenarioRenderer());
        policyBox = new JComboBox<>(ReplacementPolicy.values());
        framesBox = new JComboBox<>(new Integer[] {1, 2, 3, 4, 5, 6, 7, 8});

        //add(new JLabel(" Cenário: "));
        //add(scenarioBox);
        add(button("Input", event -> promptManual()));
        addSeparator();
        add(new JLabel(" Política: "));
        add(policyBox);
        addSeparator();
        add(new JLabel(" Frames: "));
        add(framesBox);
        addSeparator();
        add(button("Passo", event -> controller.step()));
        add(button("Play", event -> controller.play()));
        add(button("Pause", event -> controller.pause()));
        add(button("Reset", event -> controller.reset()));

        scenarioBox.addActionListener(event -> onScenarioSelected());
        policyBox.addActionListener(event -> onConfigChanged());
        framesBox.addActionListener(event -> onConfigChanged());

        onScenarioSelected();
    }

    private void onScenarioSelected() {
        if (adjusting) {
            return;
        }
        ReferenceProgram program = (ReferenceProgram) scenarioBox.getSelectedItem();
        controller.load(program);
        syncControls(program);
    }

    private void onConfigChanged() {
        if (adjusting) {
            return;
        }
        SimulationConfig current = controller.config();
        if (current == null) {
            return;
        }
        SimulationConfig updated = new SimulationConfig(
                (ReplacementPolicy) policyBox.getSelectedItem(),
                (Integer) framesBox.getSelectedItem(),
                current.pageSizeBytes(), current.seed());
        controller.reconfigure(updated);
    }

    private void syncControls(ReferenceProgram program) {
        adjusting = true;
        SimulationConfig config = program.suggestedConfig();
        policyBox.setSelectedItem(config.policy());
        framesBox.setSelectedItem(config.frameCount());
        adjusting = false;
    }

    private void promptManual() {
        String input = JOptionPane.showInputDialog(this,
                "Sequência de páginas (ex.: 1 2 3 4 1 2 5):", "Reference string manual",
                JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.isBlank()) {
            return;
        }
        try {
            ReferenceProgram program = ReferenceStringParser.parse(input);
            controller.load(program);
            syncControls(program);
        } catch (IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Entrada inválida", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton button(String caption, ActionListener action) {
        JButton button = new JButton(caption);
        button.addActionListener(action);
        return button;
    }

    private DefaultListCellRenderer scenarioRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof ReferenceProgram program) {
                    setText(program.name());
                }
                return this;
            }
        };
    }
}
