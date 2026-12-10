package siakad.view;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.EnrollmentRow;
import siakad.viewmodel.EnrollmentViewModel;

public final class StudentSchedulePanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentSchedulePanel.class.getName());

    private final EnrollmentViewModel viewModel = new EnrollmentViewModel();
    private final JLabel statusLabel = new JLabel("Memuat jadwal...");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Mata Kuliah", "ID Kelas", "Hari", "Mulai", "Selesai", "Ruang", "Dosen"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentSchedulePanel() {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        loadSchedules();
    }

    private void loadSchedules() {
        new SwingWorker<List<EnrollmentRow>, Void>() {
            @Override
            protected List<EnrollmentRow> doInBackground() throws Exception {
                return viewModel.findOwnDetailed();
            }

            @Override
            protected void done() {
                try {
                    List<EnrollmentRow> schedules = get();
                    tableModel.setRowCount(0);
                    Map<String, EnrollmentRow> uniqueSchedules = new LinkedHashMap<>();
                    for (EnrollmentRow row : schedules) {
                        String key = row.courseClassId() + "|" + row.day() + "|"
                                + row.startTime() + "|" + row.endTime();
                        uniqueSchedules.putIfAbsent(key, row);
                    }
                    for (EnrollmentRow row : uniqueSchedules.values()) {
                        tableModel.addRow(new Object[]{courseLabel(row), row.courseClassId(),
                            valueOrUnavailable(row.day()), valueOrUnavailable(row.startTime()),
                            valueOrUnavailable(row.endTime()), "Tidak tersedia", valueOrUnavailable(row.lecturerName())});
                    }
                    statusLabel.setText(schedules.isEmpty()
                            ? "Belum ada jadwal kuliah pada KST mahasiswa ini. Informasi ruang tidak tersedia pada data jadwal yang ada."
                            : "Jadwal hanya berasal dari KST mahasiswa aktif. Informasi ruang tidak tersedia pada data jadwal yang ada.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private static String courseLabel(EnrollmentRow row) {
        if (row.courseCode() == null && row.courseName() == null) return "Tidak tersedia";
        if (row.courseCode() == null) return row.courseName();
        return row.courseCode() + " - " + (row.courseName() == null ? "" : row.courseName());
    }

    private static String valueOrUnavailable(String value) {
        return value == null || value.isBlank() ? "Tidak tersedia" : value;
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student schedule could not be loaded.", exception);
        statusLabel.setText("Jadwal tidak dapat dimuat.");
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Jadwal mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
