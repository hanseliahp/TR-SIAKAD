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
import siakad.model.Lecturer;
import siakad.util.ValidationHelper;
import siakad.viewmodel.AcademicMasterViewModel;

public class LecturerPanel extends JPanel {
    private final AcademicMasterViewModel viewModel = new AcademicMasterViewModel();
    private final JTextField idField = new JTextField();
    private final JTextField nipField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField searchField = new JTextField(16);
    private final JButton searchButton = new JButton("Search");
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private int activeTasks;
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"ID", "NIP", "Name"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public LecturerPanel() {
        super(new BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "ID (manual)", idField);
        addField(form, "NIP", nipField);
        addField(form, "Name", nameField);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("NIP/name:"));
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
        final Lecturer lecturer;
        try {
            lecturer = new Lecturer(parseId(), nipField.getText().trim(), nameField.getText().trim());
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.updateLecturer(lecturer) : viewModel.insertLecturer(lecturer), changed -> {
            mutationResult(changed, update ? "Lecturer updated." : "Lecturer added.");
            reload();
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
        if (JOptionPane.showConfirmDialog(this, "Delete lecturer ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.deleteLecturer(id), changed -> {
            mutationResult(changed, "Lecturer deleted.");
            reload();
        });
    }

    private void search() {
        String keyword = searchField.getText().trim();
        runAsync(() -> keyword.isEmpty() ? viewModel.findLecturers() : viewModel.searchLecturers(keyword), this::showRows);
    }

    private void reload() {
        runAsync(viewModel::findLecturers, this::showRows);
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
        nipField.setEnabled(!busy);
        nameField.setEnabled(!busy);
        searchField.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showRows(List<Lecturer> lecturers) {
        tableModel.setRowCount(0);
        for (Lecturer lecturer : lecturers) tableModel.addRow(new Object[]{lecturer.getId(), lecturer.getNip(), lecturer.getName()});
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nipField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
    }

    private int parseId() {
        String value = idField.getText().trim();
        if (!ValidationHelper.isValidInteger(value)) throw new IllegalArgumentException("ID must be an integer.");
        return Integer.parseInt(value);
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
