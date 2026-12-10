package siakad.view;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.CourseClass;
import siakad.model.EnrollmentRow;
import siakad.model.Grade;
import siakad.model.Task;
import siakad.model.TaskGrade;
import siakad.viewmodel.EnrollmentViewModel;
import siakad.viewmodel.TaskGradeViewModel;

public final class StudentGradesPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentGradesPanel.class.getName());
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final TaskGradeViewModel taskGradeViewModel = new TaskGradeViewModel();
    private final EnrollmentViewModel enrollmentViewModel = new EnrollmentViewModel();
    private final JLabel taskStatus = new JLabel("Memuat nilai tugas...");
    private final JLabel finalStatus = new JLabel("Memuat nilai akhir...");
    private final DefaultTableModel taskTableModel = readOnlyModel(
            "Mata Kuliah", "ID Kelas", "Tugas", "Tanggal Pengumpulan", "Nilai Tugas", "Status");
    private final DefaultTableModel finalTableModel = readOnlyModel(
            "Kode Mata Kuliah", "Mata Kuliah", "SKS", "ID Kelas", "Nilai Huruf", "Bobot");

    public StudentGradesPanel() {
        setLayout(new java.awt.BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nilai Tugas", createTablePanel(taskStatus, new JTable(taskTableModel)));
        tabs.addTab("Nilai Akhir", createTablePanel(finalStatus, new JTable(finalTableModel)));
        add(tabs, java.awt.BorderLayout.CENTER);
        loadGrades();
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JPanel createTablePanel(JLabel status, JTable table) {
        JPanel panel = new JPanel(new java.awt.BorderLayout(8, 8));
        panel.add(status, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        return panel;
    }

    private void loadGrades() {
        new SwingWorker<GradeData, Void>() {
            @Override
            protected GradeData doInBackground() throws Exception {
                List<CourseClass> classes = taskGradeViewModel.findCourseClasses();
                Map<Integer, Task> tasksById = new LinkedHashMap<>();
                List<TaskGrade> taskGrades = new ArrayList<>();
                for (CourseClass courseClass : classes) {
                    List<Task> tasks = taskGradeViewModel.findTasksForClass(courseClass.getId());
                    for (Task task : tasks) {
                        tasksById.put(task.getId(), task);
                        taskGrades.addAll(taskGradeViewModel.findForClassAndTask(courseClass.getId(), task.getId()));
                    }
                }

                List<EnrollmentRow> enrollments = enrollmentViewModel.findOwnDetailed();
                Map<Integer, EnrollmentRow> courseByClass = new LinkedHashMap<>();
                for (EnrollmentRow enrollment : enrollments) {
                    courseByClass.putIfAbsent(enrollment.courseClassId(), enrollment);
                }
                return new GradeData(taskGrades, enrollments, tasksById, courseByClass);
            }

            @Override
            protected void done() {
                try {
                    showGrades(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private void showGrades(GradeData data) {
        taskTableModel.setRowCount(0);
        Set<String> seenTaskRows = new HashSet<>();
        for (TaskGrade grade : data.taskGrades()) {
            String key = grade.getTaskId() + "|" + grade.getRegistrationId();
            if (!seenTaskRows.add(key)) continue;
            Task task = data.tasksById().get(grade.getTaskId());
            EnrollmentRow enrollment = data.courseByClass().get(task == null ? -1 : task.getCourseClassId());
            String course = enrollment == null ? "Tidak tersedia" : courseLabel(enrollment);
            String submittedAt = grade.getSubmissionDate() == null ? "Tidak tersedia"
                    : DATE_FORMAT.format(grade.getSubmissionDate());
            String score = grade.getScore() == null ? "Belum dinilai"
                    : String.format(Locale.ROOT, "%.2f", grade.getScore());
            String status = grade.getId() == null ? "Belum ada catatan pengumpulan"
                    : grade.getScore() == null ? "Menunggu penilaian" : "Sudah dinilai";
            taskTableModel.addRow(new Object[]{course, task == null ? "-" : task.getCourseClassId(),
                task == null ? "Tugas tidak tersedia" : task.getTitle(), submittedAt, score, status});
        }
        taskStatus.setText(data.taskGrades().isEmpty()
                ? "Belum ada tugas pada kelas yang diikuti."
                : "Nilai tugas hanya baca; pengumpulan berkas tidak tersedia di aplikasi.");

        finalTableModel.setRowCount(0);
        Set<Integer> registrations = new HashSet<>();
        for (EnrollmentRow enrollment : data.enrollments()) {
            if (!registrations.add(enrollment.registrationId())) continue;
            String grade = enrollment.grade();
            String weight = "Tidak tersedia";
            if (grade != null && !grade.isBlank()) {
                double points = Grade.fromCode(grade).orElseThrow(
                        () -> new IllegalArgumentException("Terdapat nilai huruf yang tidak valid.")).getWeight();
                weight = String.format(Locale.ROOT, "%.1f", points);
            }
            finalTableModel.addRow(new Object[]{enrollment.courseCode(), enrollment.courseName(),
                enrollment.credits(), enrollment.courseClassId(),
                grade == null || grade.isBlank() ? "Belum tersedia" : grade, weight});
        }
        finalStatus.setText(registrations.isEmpty() ? "Belum ada data nilai akhir." : "Nilai akhir milik mahasiswa aktif (hanya baca).");
    }

    private static String courseLabel(EnrollmentRow row) {
        if (row.courseCode() == null) return row.courseName() == null ? "Tidak tersedia" : row.courseName();
        return row.courseCode() + " - " + (row.courseName() == null ? "" : row.courseName());
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student grades could not be loaded.", exception);
        taskStatus.setText("Nilai tugas tidak dapat dimuat.");
        finalStatus.setText("Nilai akhir tidak dapat dimuat.");
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Nilai mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }

    private record GradeData(List<TaskGrade> taskGrades, List<EnrollmentRow> enrollments,
            Map<Integer, Task> tasksById, Map<Integer, EnrollmentRow> courseByClass) { }
}
