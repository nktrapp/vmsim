package vmsim.ui.timeline;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import vmsim.api.StepEvent;
import vmsim.ui.common.NarrationFormatter;

public final class EventLogPanel extends JPanel {

    private final JTextArea area = new JTextArea(8, 48);

    public EventLogPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Eventos"));
        area.setEditable(false);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    public void append(StepEvent event) {
        area.append(NarrationFormatter.format(event) + System.lineSeparator());
        area.setCaretPosition(area.getDocument().getLength());
    }

    public void appendLine(String text) {
        area.append(text + System.lineSeparator());
        area.setCaretPosition(area.getDocument().getLength());
    }

    public void clear() {
        area.setText("");
    }
}
