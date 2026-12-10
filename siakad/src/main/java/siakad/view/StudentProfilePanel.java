package siakad.view;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import siakad.model.StudentProfile;
import siakad.viewmodel.StudentViewModel;

public final class StudentProfilePanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentProfilePanel.class.getName());

    private final JLabel nimValue = new JLabel("Memuat...");
    private final JLabel nameValue = new JLabel("Memuat...");
    private final JLabel programValue = new JLabel("Memuat...");
    private final JLabel facultyValue = new JLabel("Memuat...");
    private final StudentViewModel viewModel = new StudentViewModel();

    public StudentProfilePanel() {
        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel details = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        details.add(new JLabel("NIM"));
        details.add(nimValue);
        details.add(new JLabel("Nama"));
        details.add(nameValue);
        details.add(new JLabel("Program Studi"));
        details.add(programValue);
        details.add(new JLabel("Fakultas"));
        details.add(facultyValue);
        add(details, java.awt.BorderLayout.NORTH);
        loadProfile();
    }

    private void loadProfile() {
        new SwingWorker<StudentProfile, Void>() {
            @Override
            protected StudentProfile doInBackground() throws Exception {
                return viewModel.findOwnProfileDetails().orElseThrow(
                        () -> new SecurityException("Profil tidak tersedia untuk sesi mahasiswa ini."));
            }

            @Override
            protected void done() {
                try {
                    StudentProfile profile = get();
                    nimValue.setText(valueOrUnavailable(profile.nim()));
                    nameValue.setText(valueOrUnavailable(profile.name()));
                    String program = profile.studyProgramName();
                    if (profile.studyProgramCode() != null) {
                        program = profile.studyProgramCode() + " - " + (program == null ? "" : program);
                    }
                    programValue.setText(valueOrUnavailable(program));
                    facultyValue.setText(valueOrUnavailable(profile.facultyName()));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private static String valueOrUnavailable(String value) {
        return value == null || value.isBlank() ? "Tidak tersedia" : value;
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student profile could not be loaded.", exception);
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Profil mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
