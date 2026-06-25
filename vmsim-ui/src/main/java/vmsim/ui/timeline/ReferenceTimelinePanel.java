package vmsim.ui.timeline;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import vmsim.api.AccessOutcome;
import vmsim.api.SimulationSnapshot;
import vmsim.api.StepEvent;
import vmsim.ui.common.Palette;

public final class ReferenceTimelinePanel extends JPanel {

    private static final Color HIT = new Color(0x66, 0xBB, 0x6A);
    private static final Color FAULT = new Color(0xE6, 0x7E, 0x22);
    private static final Color DENY = new Color(0xC6, 0x28, 0x28);

    private AccessOutcome[] outcomes = new AccessOutcome[0];
    private int cursor = -1;

    public ReferenceTimelinePanel() {
        setBorder(BorderFactory.createTitledBorder("Reference string"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(720, 58));
    }

    public void configure(SimulationSnapshot snapshot) {
        outcomes = new AccessOutcome[snapshot.program().accesses().size()];
        cursor = -1;
        repaint();
    }

    public void step(StepEvent event) {
        int index = event.access().stepIndex();
        if (index >= 0) {
            if (index >= outcomes.length) {
                outcomes = Arrays.copyOf(outcomes, index + 1);
            }
            outcomes[index] = event.outcome();
            cursor = index;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (outcomes.length == 0) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int margin = 12;
        int top = 22;
        int height = 22;
        int cell = Math.min(28, (getWidth() - 2 * margin) / outcomes.length);
        for (int index = 0; index < outcomes.length; index++) {
            int x = margin + index * cell;
            g.setColor(colorFor(outcomes[index]));
            g.fillRect(x, top, cell - 3, height);
            boolean current = index == cursor;
            g.setColor(current ? Palette.TEXT : Palette.GRID);
            g.setStroke(new BasicStroke(current ? 2.5f : 1f));
            g.drawRect(x, top, cell - 3, height);
        }
    }

    private Color colorFor(AccessOutcome outcome) {
        if (outcome == null) {
            return Palette.FREE;
        }
        return switch (outcome) {
            case HIT -> HIT;
            case PAGE_FAULT -> FAULT;
            case PROTECTION_FAULT -> DENY;
        };
    }
}
