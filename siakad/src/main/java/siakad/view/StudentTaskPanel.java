package siakad.view;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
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
import siakad.model.Task;
import siakad.viewmodel.EnrollmentViewModel;
import siakad.viewmodel.TaskViewModel;

public final class StudentTaskPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentTaskPanel.class.getName());
    private static final DateTimeFormatter DEADLINE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final TaskViewModel taskViewModel = new TaskViewModel();
    private final EnrollmentViewModel enrollmentViewModel = new EnrollmentViewModel();
    private final JLabel statusLabel = new JLabel("Memuat daftar tugas...");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tugas", "Mata Kuliah", "ID Kelas", "Deskripsi", "Tenggat", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentTaskPanel() {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        loadTasks();
    }

    private void loadTasks() {
        new SwingWorker<TaskData, Void>() {
            @Override
            protected TaskData doInBackground() throws Exception {
                List<Task> tasks = taskViewModel.findAll();
                List<EnrollmentRow> enrollments = enrollmentViewModel.findOwnDetailed();
                Map<Integer, EnrollmentRow> courseByClass = new LinkedHashMap<>();
                for (EnrollmentRow row : enrollments) courseByClass.putIfAbsent(row.courseClassId(), row);
                return new TaskData(tasks, courseByClass);
            }

            @Override
            protected void done() {
                try {
                    TaskData data = get();
                    tableModel.setRowCount(0);
                    for (Task task : data.tasks()) {
                        EnrollmentRow enrollment = data.courseByClass().get(task.getCourseClassId());
                        String course = enrollment == null ? "Tidak tersedia"
                                : courseLabel(enrollment);
                        String description = task.getDescription();
                        String deadline = task.getDeadline() == null ? "Tidak tersedia"
                                : DEADLINE_FORMAT.format(task.getDeadline());
                        tableModel.addRow(new Object[]{task.getTitle(), course, task.getCourseClassId(),
                            description == null || description.isBlank() ? "-" : description,
                            deadline, "Status pengumpulan belum tersedia"});
                    }
                    statusLabel.setText(data.tasks().isEmpty()
                            ? "Tidak ada tugas pada kelas yang diikuti."
                            : "Daftar tugas kelas yang diikuti (hanya baca; pengumpulan berkas belum tersedia).");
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
        if (row.courseCode() == null) return row.courseName() == null ? "Tidak tersedia" : row.courseName();
        return row.courseCode() + " - " + (row.courseName() == null ? "" : row.courseName());
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student tasks could not be loaded.", exception);
        statusLabel.setText("Daftar tugas tidak dapat dimuat.");
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Daftar tugas mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }

    private record TaskData(List<Task> tasks, Map<Integer, EnrollmentRow> courseByClass) { }
}
