package siakad.view;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import siakad.model.Lecturer;
import siakad.viewmodel.LecturerViewModel;

public final class LecturerDashboardPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(LecturerDashboardPanel.class.getName());

    private final JLabel nameLabel = new JLabel("Dosen: memuat...");
    private final JLabel classCountLabel = new JLabel("Jumlah kelas: memuat...");
    private final JLabel scheduleCountLabel = new JLabel("Jumlah jadwal: memuat...");
    private final LecturerViewModel viewModel = new LecturerViewModel();

    public LecturerDashboardPanel() {
        setLayout(new java.awt.GridLayout(0, 1, 8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(nameLabel);
        add(new JLabel("Role: Dosen"));
        add(classCountLabel);
        add(scheduleCountLabel);
        loadSummary();
    }

    private void loadSummary() {
        new SwingWorker<Summary, Void>() {
            @Override
            protected Summary doInBackground() throws Exception {
                Lecturer lecturer = viewModel.findOwnProfile();
                return new Summary(lecturer, viewModel.findAssignedClasses().size(),
                        viewModel.findTeachingSchedules().size());
            }

            @Override
            protected void done() {
                try {
                    Summary summary = get();
                    nameLabel.setText("Dosen: " + summary.lecturer().getName());
                    classCountLabel.setText("Jumlah kelas diampu: " + summary.classCount());
                    scheduleCountLabel.setText("Jumlah jadwal mengajar: " + summary.scheduleCount());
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
                "Lecturer dashboard could not be loaded.", exception);
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Ringkasan dosen tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
        nameLabel.setText("Dosen: tidak tersedia");
        classCountLabel.setText("Jumlah kelas: tidak tersedia");
        scheduleCountLabel.setText("Jumlah jadwal: tidak tersedia");
    }

    private record Summary(Lecturer lecturer, int classCount, int scheduleCount) { }
}
