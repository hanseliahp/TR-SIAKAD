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
import siakad.model.Student;
import siakad.util.ValidationHelper;
import siakad.viewmodel.StudentViewModel;

public class StudentView extends JPanel {
    private final StudentViewModel viewModel = new StudentViewModel();
    private final JTextField idField = new JTextField();
    private final JTextField nimField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField programIdField = new JTextField();
    private final JTextField searchField = new JTextField(16);
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton searchButton = new JButton("Search");
    private int activeTasks;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "NIM", "Name", "Study Program ID"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public StudentView() {
        super(new BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "ID (manual)", idField);
        addField(form, "NIM", nimField);
        addField(form, "Student name", nameField);
        addField(form, "Study program ID (optional)", programIdField);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Search NIM/name:"));
        actions.add(searchField);
        actions.add(searchButton);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteSelected());
        refreshButton.addActionListener(event -> reload());
        searchButton.addActionListener(event -> search());
        searchField.addActionListener(event -> search());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });
        reload();
    }

    private void save(boolean update) {
        final Student student;
        try {
            student = new Student(parseInt(idField, "ID"), nimField.getText().trim(),
                    nameField.getText().trim(), parseOptionalInt(programIdField, "Study program ID"));
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.update(student) : viewModel.insert(student), changed -> {
            showMutationResult(changed, update ? "Student updated." : "Student added.");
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
        if (JOptionPane.showConfirmDialog(this, "Delete student ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.delete(id), changed -> {
            showMutationResult(changed, "Student deleted.");
            reload();
        });
    }

    private void search() {
        String keyword = searchField.getText().trim();
        runAsync(() -> keyword.isEmpty() ? viewModel.findAll() : viewModel.search(keyword), this::showRows);
    }

    private void reload() {
        runAsync(viewModel::findAll, this::showRows);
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
        nimField.setEnabled(!busy);
        nameField.setEnabled(!busy);
        programIdField.setEnabled(!busy);
        searchField.setEnabled(!busy);
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showRows(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            tableModel.addRow(new Object[]{student.getId(), student.getNim(), student.getName(), student.getStudyProgramId()});
        }
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nimField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        Object programId = tableModel.getValueAt(row, 3);
        programIdField.setText(programId == null ? "" : String.valueOf(programId));
    }

    private static void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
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

    private void showMutationResult(boolean changed, String successMessage) {
        JOptionPane.showMessageDialog(this, changed ? successMessage : "No row changed (record not found or unchanged).",
                "SIAKAD", changed ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showError(Throwable exception) {
        String message = exception.getMessage();
        JOptionPane.showMessageDialog(this, message == null ? exception.toString() : message,
                "Operation failed", JOptionPane.ERROR_MESSAGE);
    }
}
