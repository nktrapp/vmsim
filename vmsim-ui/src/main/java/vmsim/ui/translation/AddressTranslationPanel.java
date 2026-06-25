package vmsim.ui.translation;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import vmsim.api.AddressField;
import vmsim.api.AddressTranslation;
import vmsim.api.FaultResolution;
import vmsim.api.LookupStep;
import vmsim.api.StepEvent;
import vmsim.ui.common.Palette;

public final class AddressTranslationPanel extends JPanel {

    private static final Color[] FIELD_COLORS = {new Color(0x42, 0xA5, 0xF5), new Color(0xFF, 0xA7, 0x26)};
    private static final Color HIT_COLOR = new Color(0x2E, 0x7D, 0x32);
    private static final Color FAULT_COLOR = new Color(0xE6, 0x7E, 0x22);
    private static final Color DENY_COLOR = new Color(0xC6, 0x28, 0x28);

    private StepEvent event;

    public AddressTranslationPanel() {
        setBorder(BorderFactory.createTitledBorder("Tradução de endereço"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(720, 160));
    }

    public void update(StepEvent event) {
        this.event = event;
        repaint();
    }

    public void clear() {
        this.event = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Palette.TEXT);
        if (event == null) {
            g.setFont(getFont().deriveFont(Font.ITALIC, 13f));
            g.drawString("Aguardando o próximo acesso…", 16, 40);
            return;
        }
        AddressTranslation translation = event.translation();
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Virtual: 0x" + Long.toHexString(translation.virtualAddress()), 16, 30);

        int x = 16;
        int y = 48;
        List<AddressField> fields = translation.fields();
        for (int index = 0; index < fields.size(); index++) {
            x = paintField(g, fields.get(index), x, y, FIELD_COLORS[index % FIELD_COLORS.length]) + 10;
        }

        g.setColor(Palette.TEXT);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g.drawString("→", x, y + 30);
        x += 24;
        String note = translation.lookupPath().isEmpty() ? "" : firstNote(translation.lookupPath());
        g.drawString(note, x, y + 22);

        paintResult(g, translation, 16, y + 64);
    }

    private int paintField(Graphics2D g, AddressField field, int x, int y, Color color) {
        int width = 150;
        int height = 48;
        g.setColor(color);
        g.fillRoundRect(x, y, width, height, 10, 10);
        g.setColor(Palette.GRID);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, width, height, 10, 10);
        g.setColor(Palette.TEXT_LIGHT);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(field.labelPt() + " = " + field.value(), x + 8, y + 20);
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        g.drawString("bits [" + field.bitHigh() + ".." + field.bitLow() + "]", x + 8, y + 38);
        return x + width;
    }

    private void paintResult(Graphics2D g, AddressTranslation translation, int x, int y) {
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        String physical = translation.physicalAddress().isPresent()
                ? "Físico: 0x" + Long.toHexString(translation.physicalAddress().getAsLong())
                + (translation.resolvedFrame().isPresent() ? " (frame " + translation.resolvedFrame().getAsInt() + ")" : "")
                : "";
        switch (event.outcome()) {
            case HIT -> {
                g.setColor(HIT_COLOR);
                g.drawString("ACERTO — " + physical, x, y);
            }
            case PAGE_FAULT -> {
                g.setColor(FAULT_COLOR);
                g.drawString("FALTA DE PÁGINA — página trazida do disco; " + physical, x, y);
            }
            case PROTECTION_FAULT -> {
                g.setColor(DENY_COLOR);
                g.drawString("FALTA DE PROTEÇÃO — acesso negado", x, y);
            }
        }
        FaultResolution resolution = event.resolution();
        if (resolution != null && resolution.victimFrame() != null) {
            String reason = resolution.policyHint().perFrameMetric().get(resolution.victimFrame());
            if (reason != null) {
                g.setColor(Palette.TEXT);
                g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
                g.drawString("Vítima: " + reason, x, y + 18);
            }
        }
    }

    private String firstNote(List<LookupStep> path) {
        return path.get(0).notePt();
    }
}
