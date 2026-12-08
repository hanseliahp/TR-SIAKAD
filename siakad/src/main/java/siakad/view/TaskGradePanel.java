package siakad.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.CourseClass;
import siakad.model.Task;
import siakad.model.TaskGrade;
import siakad.viewmodel.TaskGradeViewModel;

public final class TaskGradePanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(TaskGradePanel.class.getName());
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TaskGradeViewModel viewModel = new TaskGradeViewModel();
    private final JComboBox<CourseClass> courseClassCombo = new JComboBox<>();
    private final JComboBox<Task> taskCombo = new JComboBox<>();
    private final JTextField recordIdField = new JTextField();
    private final JTextField submissionDateField = new JTextField();
    private final JTextField scoreField = new JTextField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Record ID", "Registration ID", "Student ID", "NIM", "Student", "Submission", "Submitted at", "Score", "Grading status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton saveButton = new JButton("Save submission / score");
    private final JButton refreshButton = new JButton("Refresh");
    private int activeTasks;
    private boolean initializingSelectors;

    public TaskGradePanel() {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Course class"));
        form.add(courseClassCombo);
        form.add(new JLabel("Task for selected class"));
        form.add(taskCombo);
        form.add(new JLabel("Grade record ID (required for a new record)"));
        form.add(recordIdField);
        form.add(new JLabel("Submission date (optional, yyyy-MM-dd HH:mm:ss)"));
        form.add(submissionDateField);
        form.add(new JLabel("Task score (optional, 0-100)"));
        form.add(scoreField);
        add(form, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.add(saveButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        configureRenderers();
        siakad.util.IndonesianUi.localize(this);
        courseClassCombo.addActionListener(event -> {
            if (!initializingSelectors) loadTasksForSelection();
        });
        taskCombo.addActionListener(event -> {
            if (!initializingSelectors) loadGradesForSelection();
        });
        saveButton.addActionListener(event -> saveSelected());
        refreshButton.addActionListener(event -> refreshClasses());
        refreshClasses();
    }

    private void configureRenderers() {
        courseClassCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(siakad.util.IndonesianUi.translate(value instanceof CourseClass courseClass
                        ? "Course class " + courseClass.getId() : value == null ? "Select a course class" : value.toString()));
                return this;
            }
        });
        taskCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Task task ? task.getId() + " - " + task.getTitle()
                        : value == null ? "Select a task" : value.toString());
                return this;
            }
        });
    }

    private void refreshClasses() {
        runAsync(viewModel::findCourseClasses, classes -> {
            initializingSelectors = true;
            courseClassCombo.setModel(new DefaultComboBoxModel<>(classes.toArray(CourseClass[]::new)));
            initializingSelectors = false;
            clearGrades();
            if (courseClassCombo.getSelectedItem() instanceof CourseClass) loadTasksForSelection();
            else setTasks(List.of());
        });
    }

    private void loadTasksForSelection() {
        if (!(courseClassCombo.getSelectedItem() instanceof CourseClass selectedClass)) {
            setTasks(List.of());
            clearGrades();
            return;
        }
        int classId = selectedClass.getId();
        runAsync(() -> viewModel.findTasksForClass(classId), tasks -> {
            if (selectedClassId() != classId) return;
            setTasks(tasks);
            if (taskCombo.getSelectedItem() instanceof Task selectedTask) loadGrades(classId, selectedTask.getId());
            else clearGrades();
        });
    }

    private void setTasks(List<Task> tasks) {
        initializingSelectors = true;
        taskCombo.setModel(new DefaultComboBoxModel<>(tasks.toArray(Task[]::new)));
        initializingSelectors = false;
    }

    private void loadGradesForSelection() {
        Integer classId = selectedClassId();
        Object selection = taskCombo.getSelectedItem();
        if (classId == null || !(selection instanceof Task task)) {
            clearGrades();
            return;
        }
        loadGrades(classId, task.getId());
    }

    private void loadGrades(int classId, int taskId) {
        runAsync(() -> viewModel.findForClassAndTask(classId, taskId), grades -> {
            if (selectedClassId() != classId || selectedTaskId() != taskId) return;
            showRows(grades);
        });
    }

    private Integer selectedClassId() {
        return courseClassCombo.getSelectedItem() instanceof CourseClass courseClass ? courseClass.getId() : null;
    }

    private Integer selectedTaskId() {
        return taskCombo.getSelectedItem() instanceof Task task ? task.getId() : null;
    }

    private void saveSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError(new IllegalArgumentException("Select a registered student to record or update."));
            return;
        }
        Integer classId = selectedClassId();
        Integer taskId = selectedTaskId();
        if (classId == null || taskId == null) {
            showError(new IllegalArgumentException("Select a course class and one of its tasks."));
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        try {
            String dateText = submissionDateField.getText().trim();
            LocalDateTime submission = dateText.isEmpty() ? null : LocalDateTime.parse(dateText, DATE_FORMAT);
            String scoreText = scoreField.getText().trim();
            Double score = scoreText.isEmpty() ? null : Double.valueOf(scoreText);
            String recordText = recordIdField.getText().trim();
            Integer recordId = recordText.isEmpty() ? null : parsePositiveId(recordText);
            int registrationId = (Integer) tableModel.getValueAt(modelRow, 1);
            int studentId = (Integer) tableModel.getValueAt(modelRow, 2);
            TaskGrade grade = new TaskGrade(recordId, taskId, registrationId, studentId, null, null, submission, score);
            runAsync(() -> viewModel.save(classId, grade), saved -> {
                JOptionPane.showMessageDialog(this, "Data pengumpulan/nilai tugas berhasil disimpan.", "SIAKAD", JOptionPane.INFORMATION_MESSAGE);
                loadGrades(classId, taskId);
            });
        } catch (NumberFormatException | DateTimeParseException exception) {
            showError(new IllegalArgumentException("Enter a positive record ID, valid optional score, and date in yyyy-MM-dd HH:mm:ss format.", exception));
        } catch (IllegalArgumentException exception) {
            showError(exception);
        }
    }

    private static int parsePositiveId(String value) {
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Record ID must be a positive integer.", exception);
        }
    }

    private void showRows(List<TaskGrade> grades) {
        tableModel.setRowCount(0);
        for (TaskGrade grade : grades) {
            boolean submitted = grade.getSubmissionDate() != null;
            tableModel.addRow(new Object[]{grade.getId(), grade.getRegistrationId(), grade.getStudentId(),
                grade.getStudentNumber(), grade.getStudentName(), submitted ? "Sudah Dikumpulkan" : "Belum Dikumpulkan",
                submitted ? DATE_FORMAT.format(grade.getSubmissionDate()) : "",
                grade.getScore(), grade.getScore() == null ? "Belum Dinilai" : "Sudah Dinilai"});
        }
    }

    private void clearGrades() {
        tableModel.setRowCount(0);
        recordIdField.setText("");
        submissionDateField.setText("");
        scoreField.setText("");
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        Object recordId = tableModel.getValueAt(row, 0);
        recordIdField.setText(recordId == null ? "" : String.valueOf(recordId));
        Object date = tableModel.getValueAt(row, 6);
        submissionDateField.setText(date == null ? "" : String.valueOf(date));
        Object score = tableModel.getValueAt(row, 7);
        scoreField.setText(score == null ? "" : String.valueOf(score));
    }

    private <T> void runAsync(java.util.concurrent.Callable<T> operation,
            java.util.function.Consumer<T> onSuccess) {
        if (activeTasks++ == 0) setBusy(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return operation.call(); }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                } finally {
                    activeTasks--;
                    setBusy(activeTasks > 0);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        courseClassCombo.setEnabled(!busy);
        taskCombo.setEnabled(!busy);
        recordIdField.setEnabled(!busy);
        submissionDateField.setEnabled(!busy);
        scoreField.setEnabled(!busy);
        table.setEnabled(!busy);
        saveButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Task submission / grading operation failed.", exception);
        String message = siakad.util.IndonesianUi.errorMessage(exception, "Operasi pengumpulan atau penilaian tugas tidak dapat diselesaikan.");
        JOptionPane.showMessageDialog(this, message,
                "Operasi Tugas Gagal", JOptionPane.ERROR_MESSAGE);
    }
}
