package vmsim.ui.stats;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import vmsim.api.StatsSnapshot;

public final class StatsDashboardPanel extends JPanel {

    private final JLabel accesses = valueLabel();
    private final JLabel hits = valueLabel();
    private final JLabel faults = valueLabel();
    private final JLabel coldCapacity = valueLabel();

    public StatsDashboardPanel() {
        setBorder(BorderFactory.createTitledBorder("Estatísticas"));
        setLayout(new GridLayout(0, 2, 8, 4));
        addRow("Acessos", accesses);
        addRow("Acertos", hits);
        addRow("Faltas", faults);
        addRow("Frias / capacidade", coldCapacity);
    }

    public void update(StatsSnapshot stats) {
        accesses.setText(Integer.toString(stats.accesses()));
        hits.setText(Integer.toString(stats.hits()));
        faults.setText(Integer.toString(stats.faults()));
        coldCapacity.setText(stats.coldMisses() + " / " + stats.capacityMisses());
    }

    private void addRow(String caption, JLabel value) {
        add(new JLabel(caption));
        add(value);
    }

    private JLabel valueLabel() {
        return new JLabel("0");
    }
}
