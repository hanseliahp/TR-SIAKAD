package siakad.app;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import siakad.view.LoginFrame;

public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        javax.swing.UIManager.put("OptionPane.okButtonText", "Oke");
        javax.swing.UIManager.put("OptionPane.yesButtonText", "Ya");
        javax.swing.UIManager.put("OptionPane.noButtonText", "Tidak");
        javax.swing.UIManager.put("OptionPane.cancelButtonText", "Batal");
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame().setVisible(true);
            } catch (RuntimeException exception) {
                LOGGER.log(Level.SEVERE, "Could not start SIAKAD.", exception);
                JOptionPane.showMessageDialog(null,
                        siakad.util.IndonesianUi.errorMessage(exception, "SIAKAD tidak dapat dimulai."),
                        "Gagal Memulai Aplikasi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
