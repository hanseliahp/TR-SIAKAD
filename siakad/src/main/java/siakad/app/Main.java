package siakad.app;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import siakad.view.AcademicMainFrame;

public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new AcademicMainFrame().setVisible(true);
            } catch (RuntimeException exception) {
                LOGGER.log(Level.SEVERE, "Could not start SIAKAD.", exception);
                JOptionPane.showMessageDialog(null,
                        "Could not start SIAKAD: " + exception.getMessage(),
                        "Startup failed", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
