package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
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
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.CourseClass;
import siakad.model.Enrollment;
import siakad.model.Student;
import siakad.util.ValidationHelper;
import siakad.viewmodel.EnrollmentViewModel;

public class EnrollmentPanel extends JPanel {
    private final EnrollmentViewModel viewModel = new EnrollmentViewModel();
    private final JTextField idField = new JTextField();
    private final JTextField gradeField = new JTextField();
    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private final JComboBox<CourseClass> courseClassCombo = new JComboBox<>();
    private final JButton addButton = new JButton("Register");
    private final JButton updateButton = new JButton("Update grade/details");
    private final JButton deleteButton = new JButton("Remove registration");
    private final JButton refreshButton = new JButton("Refresh");
    private int activeTasks;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Registration ID", "Student ID", "Course Class ID", "Grade"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public EnrollmentPanel() {
        super(new BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof Student student) setText(student.getId() + " - " + student.getNim() + " - " + student.getName());
                return this;
            }
        });
        courseClassCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof CourseClass courseClass) setText("Course class " + courseClass.getId());
                return this;
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "Registration ID (manual)", idField);
        addField(form, "Student", studentCombo);
        addField(form, "Course class", courseClassCombo);
        addField(form, "Grade (optional, max 2 characters)", gradeField);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteSelected());
        refreshButton.addActionListener(event -> refresh());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });
        refresh();
    }

    private void refresh() {
        runAsync(() -> new RefreshData(viewModel.findStudents(), viewModel.findCourseClasses(), viewModel.findAll()), this::showRefreshData);
    }

    private void showRefreshData(RefreshData data) {
        studentCombo.setModel(new DefaultComboBoxModel<>(data.students().toArray(Student[]::new)));
        courseClassCombo.setModel(new DefaultComboBoxModel<>(data.courseClasses().toArray(CourseClass[]::new)));
        showRows(data.enrollments());
    }

    private void save(boolean update) {
        final Enrollment enrollment;
        try {
            Student student = (Student) studentCombo.getSelectedItem();
            CourseClass courseClass = (CourseClass) courseClassCombo.getSelectedItem();
            if (student == null || courseClass == null) {
                throw new IllegalArgumentException("Select an existing student and course class.");
            }
            String grade = gradeField.getText().trim();
            enrollment = new Enrollment(parseId(), student.getId(), courseClass.getId(), grade.isEmpty() ? null : grade);
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.update(enrollment) : viewModel.insert(enrollment), changed -> {
            mutationResult(changed, update ? "Registration updated." : "Student registered.");
            refresh();
        });
    }

    private void deleteSelected() {
        final int id;
        try {
            id = parseId();
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Remove registration ID " + id + "?", "Confirm removal",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.delete(id), changed -> {
            mutationResult(changed, "Registration removed.");
            refresh();
        });
    }

    private <T> void runAsync(Callable<T> operation, Consumer<T> onSuccess) {
        if (activeTasks++ == 0) setBusy(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return operation.call();
            }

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
        idField.setEnabled(!busy);
        gradeField.setEnabled(!busy);
        studentCombo.setEnabled(!busy);
        courseClassCombo.setEnabled(!busy);
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showRows(List<Enrollment> enrollments) {
        tableModel.setRowCount(0);
        for (Enrollment enrollment : enrollments) {
            tableModel.addRow(new Object[]{enrollment.getId(), enrollment.getStudentId(),
                enrollment.getCourseClassId(), enrollment.getGrade()});
        }
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        selectStudent((Integer) tableModel.getValueAt(row, 1));
        selectCourseClass((Integer) tableModel.getValueAt(row, 2));
        Object grade = tableModel.getValueAt(row, 3);
        gradeField.setText(grade == null ? "" : String.valueOf(grade));
    }

    private void selectStudent(Integer id) {
        for (int index = 0; index < studentCombo.getItemCount(); index++) {
            if (id != null && studentCombo.getItemAt(index).getId() == id) {
                studentCombo.setSelectedIndex(index);
                return;
            }
        }
        studentCombo.setSelectedItem(null);
    }

    private void selectCourseClass(Integer id) {
        for (int index = 0; index < courseClassCombo.getItemCount(); index++) {
            if (id != null && courseClassCombo.getItemAt(index).getId() == id) {
                courseClassCombo.setSelectedIndex(index);
                return;
            }
        }
        courseClassCombo.setSelectedItem(null);
    }

    private int parseId() {
        String value = idField.getText().trim();
        if (!ValidationHelper.isValidInteger(value)) throw new IllegalArgumentException("Registration ID must be an integer.");
        return Integer.parseInt(value);
    }

    private static void addField(JPanel panel, String label, java.awt.Component field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void mutationResult(boolean changed, String success) {
        JOptionPane.showMessageDialog(this, changed ? success : "No row changed (record not found or unchanged).",
                "SIAKAD", changed ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showError(Throwable exception) {
        String message = exception.getMessage();
        JOptionPane.showMessageDialog(this, message == null ? exception.toString() : message,
                "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    private record RefreshData(List<Student> students, List<CourseClass> courseClasses, List<Enrollment> enrollments) { }
}
