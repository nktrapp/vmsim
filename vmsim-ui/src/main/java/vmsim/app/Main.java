package vmsim.app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new SimulatorFrame().setVisible(true);
        });
    }
}
