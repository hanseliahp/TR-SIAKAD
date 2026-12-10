package siakad.view;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import siakad.model.EnrollmentRow;
import siakad.model.StudentProfile;
import siakad.model.Task;
import siakad.viewmodel.EnrollmentViewModel;
import siakad.viewmodel.StudentViewModel;
import siakad.viewmodel.TaskViewModel;

public final class StudentDashboardPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentDashboardPanel.class.getName());

    private final JLabel nameLabel = new JLabel("Mahasiswa: memuat...");
    private final JLabel kstLabel = new JLabel("Mata kuliah terdaftar: memuat...");
    private final JLabel taskLabel = new JLabel("Tugas tersedia: memuat...");
    private final StudentViewModel studentViewModel = new StudentViewModel();
    private final EnrollmentViewModel enrollmentViewModel = new EnrollmentViewModel();
    private final TaskViewModel taskViewModel = new TaskViewModel();

    public StudentDashboardPanel() {
        setLayout(new java.awt.GridLayout(0, 1, 8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(nameLabel);
        add(new JLabel("Role: Mahasiswa"));
        add(kstLabel);
        add(taskLabel);
        loadSummary();
    }

    private void loadSummary() {
        new SwingWorker<Summary, Void>() {
            @Override
            protected Summary doInBackground() throws Exception {
                StudentProfile profile = studentViewModel.findOwnProfileDetails().orElseThrow(
                        () -> new SecurityException("Profil tidak tersedia untuk sesi mahasiswa ini."));
                List<EnrollmentRow> enrollments = enrollmentViewModel.findOwnDetailed();
                Set<Integer> registrations = new HashSet<>();
                for (EnrollmentRow row : enrollments) registrations.add(row.registrationId());
                List<Task> tasks = taskViewModel.findAll();
                return new Summary(profile.name(), registrations.size(), tasks.size());
            }

            @Override
            protected void done() {
                try {
                    Summary summary = get();
                    nameLabel.setText("Mahasiswa: " + summary.name());
                    kstLabel.setText("Mata kuliah terdaftar: " + summary.courseCount());
                    taskLabel.setText("Tugas tersedia: " + summary.taskCount());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student dashboard could not be loaded.", exception);
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Ringkasan mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
        nameLabel.setText("Mahasiswa: tidak tersedia");
        kstLabel.setText("Mata kuliah terdaftar: tidak tersedia");
        taskLabel.setText("Tugas tersedia: tidak tersedia");
    }

    private record Summary(String name, int courseCount, int taskCount) { }
}
