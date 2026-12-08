package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Course;
import siakad.util.ValidationHelper;
import siakad.viewmodel.AcademicMasterViewModel;

public class CoursePanel extends JPanel {
    private final AcademicMasterViewModel viewModel = new AcademicMasterViewModel();
    private final JTextField idField = new JTextField();
    private final JTextField programIdField = new JTextField();
    private final JTextField codeField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField creditsField = new JTextField();
    private final JTextField searchField = new JTextField(16);
    private final JButton searchButton = new JButton("Search");
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private int activeTasks;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Program ID", "Code", "Course", "SKS"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public CoursePanel() {
        super(new BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "ID (manual)", idField);
        addField(form, "Study program ID (optional)", programIdField);
        addField(form, "Course code", codeField);
        addField(form, "Course name", nameField);
        addField(form, "SKS", creditsField);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Code/name:"));
        actions.add(searchField);
        actions.add(searchButton);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> search());
        searchField.addActionListener(event -> search());
        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteSelected());
        refreshButton.addActionListener(event -> reload());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });
        reload();
    }

    private void save(boolean update) {
        final Course course;
        try {
            course = new Course(parseInt(idField, "ID"), parseOptionalInt(programIdField, "Study program ID"),
                    codeField.getText().trim(), nameField.getText().trim(), parseInt(creditsField, "SKS"));
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.updateCourse(course) : viewModel.insertCourse(course), changed -> {
            mutationResult(changed, update ? "Course updated." : "Course added.");
            reload();
        });
    }

    private void deleteSelected() {
        final int id;
        try {
            id = parseInt(idField, "ID");
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete course ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.deleteCourse(id), changed -> {
            mutationResult(changed, "Course deleted.");
            reload();
        });
    }

    private void search() {
        String keyword = searchField.getText().trim();
        runAsync(() -> keyword.isEmpty() ? viewModel.findCourses() : viewModel.searchCourses(keyword), this::showRows);
    }

    private void reload() {
        runAsync(viewModel::findCourses, this::showRows);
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
        programIdField.setEnabled(!busy);
        codeField.setEnabled(!busy);
        nameField.setEnabled(!busy);
        creditsField.setEnabled(!busy);
        searchField.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showRows(List<Course> courses) {
        tableModel.setRowCount(0);
        for (Course course : courses) {
            tableModel.addRow(new Object[]{course.getId(), course.getStudyProgramId(), course.getCode(), course.getName(), course.getCredits()});
        }
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        Object programId = tableModel.getValueAt(row, 1);
        programIdField.setText(programId == null ? "" : String.valueOf(programId));
        codeField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        creditsField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private int parseInt(JTextField field, String label) {
        String value = field.getText().trim();
        if (!ValidationHelper.isValidInteger(value)) throw new IllegalArgumentException(label + " must be an integer.");
        return Integer.parseInt(value);
    }

    private Integer parseOptionalInt(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) return null;
        if (!ValidationHelper.isValidInteger(value)) throw new IllegalArgumentException(label + " must be an integer or blank.");
        return Integer.valueOf(value);
    }

    private static void addField(JPanel panel, String label, JTextField field) {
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
}
