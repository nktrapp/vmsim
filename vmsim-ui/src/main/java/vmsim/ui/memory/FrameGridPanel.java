package vmsim.ui.memory;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import vmsim.api.FrameView;
import vmsim.api.MemorySnapshot;
import vmsim.api.SwapItemView;
import vmsim.ui.common.Palette;

public final class FrameGridPanel extends JPanel {

    private static final int CELL_WIDTH = 96;
    private static final int CELL_HEIGHT = 64;
    private static final int GAP = 10;
    private static final int COLUMNS = 8;

    private List<FrameView> frames = List.of();
    private List<SwapItemView> swap = List.of();

    public FrameGridPanel() {
        setBorder(BorderFactory.createTitledBorder("Memória física (frames) e disco/swap"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(COLUMNS * (CELL_WIDTH + GAP) + GAP, 320));
    }

    public void update(MemorySnapshot memory) {
        this.frames = memory.frames();
        this.swap = memory.swap();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int originX = GAP;
        int originY = GAP + 6;
        for (int index = 0; index < frames.size(); index++) {
            FrameView frame = frames.get(index);
            int column = index % COLUMNS;
            int row = index / COLUMNS;
            int x = originX + column * (CELL_WIDTH + GAP);
            int y = originY + row * (CELL_HEIGHT + GAP);
            paintFrame(g, frame, x, y);
        }
        int rows = Math.max(1, (frames.size() + COLUMNS - 1) / COLUMNS);
        paintSwap(g, originX, originY + rows * (CELL_HEIGHT + GAP) + 16);
    }

    private void paintSwap(Graphics2D g, int originX, int y) {
        g.setColor(Palette.TEXT);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString("Disco / swap (páginas não residentes):", originX, y);
        int boxWidth = 86;
        int boxHeight = 30;
        int boxGap = 8;
        int boxY = y + 10;
        for (int index = 0; index < swap.size(); index++) {
            SwapItemView item = swap.get(index);
            int x = originX + index * (boxWidth + boxGap);
            g.setColor(new Color(0xCF, 0xD8, 0xDC));
            g.fillRoundRect(x, boxY, boxWidth, boxHeight, 8, 8);
            g.setColor(Palette.GRID);
            g.drawRoundRect(x, boxY, boxWidth, boxHeight, 8, 8);
            g.setColor(Palette.TEXT);
            g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            g.drawString(item.labelPt(), x + 6, boxY + 19);
        }
    }

    private void paintFrame(Graphics2D g, FrameView frame, int x, int y) {
        Color fill = frame.free() ? Palette.FREE : (frame.justLoaded() ? Palette.JUST_LOADED : Palette.OCCUPIED);
        g.setColor(fill);
        g.fillRoundRect(x, y, CELL_WIDTH, CELL_HEIGHT, 12, 12);
        g.setColor(Palette.GRID);
        g.setStroke(new java.awt.BasicStroke(1.5f));
        g.drawRoundRect(x, y, CELL_WIDTH, CELL_HEIGHT, 12, 12);

        g.setColor(frame.free() ? Palette.TEXT : Palette.TEXT_LIGHT);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString("Frame " + frame.index(), x + 8, y + 18);
        if (!frame.free()) {
            g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            g.drawString(frame.labelPt(), x + 8, y + 40);
            String bits = frame.referenced() ? "R" : "-";
            g.drawString(bits, x + 8, y + 56);
        }
        if (frame.victim()) {
            int badgeWidth = 32;
            g.setColor(Palette.VICTIM);
            g.fillRoundRect(x + CELL_WIDTH - badgeWidth - 4, y + 4, badgeWidth, 14, 6, 6);
            g.setColor(Palette.TEXT_LIGHT);
            g.setFont(getFont().deriveFont(Font.BOLD, 9f));
            g.drawString("troca", x + CELL_WIDTH - badgeWidth - 1, y + 14);
        }
    }
}
