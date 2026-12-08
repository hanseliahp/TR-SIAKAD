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
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.CourseClass;
import siakad.model.Task;
import siakad.viewmodel.TaskViewModel;

public final class TaskPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(TaskPanel.class.getName());
    private static final String ALL_CLASSES = "All course classes";
    private static final DateTimeFormatter DEADLINE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TaskViewModel viewModel = new TaskViewModel();
    private final JTextField idField = new JTextField();
    private final JComboBox<CourseClass> courseClassCombo = new JComboBox<>();
    private final JComboBox<Object> filterCombo = new JComboBox<>();
    private final JTextField titleField = new JTextField();
    private final JTextField deadlineField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(3, 30);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Task ID", "Class ID", "Title", "Description", "Deadline"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton showAllButton = new JButton("Show all");
    private final JButton refreshButton = new JButton("Refresh");
    private int activeTasks;
    private boolean initializingFilters;

    public TaskPanel() {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Task ID (manual)"));
        form.add(idField);
        form.add(new JLabel("Course class"));
        form.add(courseClassCombo);
        form.add(new JLabel("Filter list"));
        form.add(filterCombo);
        form.add(new JLabel("Title (required, max 150)"));
        form.add(titleField);
        form.add(new JLabel("Deadline (yyyy-MM-dd HH:mm:ss)"));
        form.add(deadlineField);
        form.add(new JLabel("Description"));
        form.add(new JScrollPane(descriptionArea));
        add(form, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(showAllButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        configureClassRenderers();
        siakad.util.IndonesianUi.localize(this);
        filterCombo.addActionListener(event -> filterTasks());
        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteSelected());
        showAllButton.addActionListener(event -> loadTasks(null));
        refreshButton.addActionListener(event -> refreshData());
        refreshData();
    }

    private void configureClassRenderers() {
        courseClassCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(classLabel(value));
                return this;
            }
        });
        filterCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(classLabel(value));
                return this;
            }
        });
    }

    private static String classLabel(Object value) {
        return siakad.util.IndonesianUi.translate(value instanceof CourseClass courseClass
                ? "Course class " + courseClass.getId()
                : value == null ? "Select a course class" : value.toString());
    }

    private void refreshData() {
        runAsync(() -> new RefreshData(viewModel.findCourseClasses(), viewModel.findAll()), data -> {
            courseClassCombo.setModel(new DefaultComboBoxModel<>(data.classes().toArray(CourseClass[]::new)));
            initializingFilters = true;
            DefaultComboBoxModel<Object> filters = new DefaultComboBoxModel<>();
            filters.addElement(ALL_CLASSES);
            data.classes().forEach(filters::addElement);
            filterCombo.setModel(filters);
            filterCombo.setSelectedItem(ALL_CLASSES);
            initializingFilters = false;
            showRows(data.tasks());
        });
    }

    private void filterTasks() {
        if (initializingFilters) return;
        Object selection = filterCombo.getSelectedItem();
        loadTasks(selection instanceof CourseClass courseClass ? courseClass.getId() : null);
    }

    private void loadTasks(Integer classId) {
        runAsync(() -> classId == null ? viewModel.findAll() : viewModel.findByCourseClassId(classId), this::showRows);
    }

    private void save(boolean update) {
        try {
            CourseClass selectedClass = (CourseClass) courseClassCombo.getSelectedItem();
            if (selectedClass == null) throw new IllegalArgumentException("Select a course class.");
            int id = parseId();
            LocalDateTime deadline = LocalDateTime.parse(deadlineField.getText().trim(), DEADLINE_FORMAT);
            Task task = new Task(id, selectedClass.getId(), titleField.getText().trim(),
                    descriptionArea.getText().trim().isEmpty() ? null : descriptionArea.getText().trim(), deadline);
            runAsync(() -> update ? viewModel.update(task) : viewModel.insert(task), changed -> {
                showMutationResult(changed, update ? "Task updated." : "Task added.");
                loadTasksForCurrentFilter();
            });
        } catch (NumberFormatException | DateTimeParseException exception) {
            showError(new IllegalArgumentException("Enter a positive task ID and deadline in yyyy-MM-dd HH:mm:ss format.", exception));
        } catch (IllegalArgumentException exception) {
            showError(exception);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError(new IllegalArgumentException("Select a task to delete."));
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        if (JOptionPane.showConfirmDialog(this, "Hapus tugas " + id + "?", "Konfirmasi Penghapusan",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.delete(id), changed -> {
            showMutationResult(changed, "Task deleted.");
            loadTasksForCurrentFilter();
        });
    }

    private void loadTasksForCurrentFilter() {
        Object selection = filterCombo.getSelectedItem();
        loadTasks(selection instanceof CourseClass courseClass ? courseClass.getId() : null);
    }

    private int parseId() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Task ID must be a positive integer.", exception);
        }
    }

    private void showRows(List<Task> tasks) {
        tableModel.setRowCount(0);
        for (Task task : tasks) {
            tableModel.addRow(new Object[]{task.getId(), task.getCourseClassId(), task.getTitle(),
                task.getDescription(), task.getDeadline() == null ? "" : DEADLINE_FORMAT.format(task.getDeadline())});
        }
    }

    private void populateForm() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        selectClass((Integer) tableModel.getValueAt(row, 1));
        titleField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        Object description = tableModel.getValueAt(row, 3);
        descriptionArea.setText(description == null ? "" : String.valueOf(description));
        deadlineField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void selectClass(int id) {
        for (int index = 0; index < courseClassCombo.getItemCount(); index++) {
            if (courseClassCombo.getItemAt(index).getId() == id) {
                courseClassCombo.setSelectedIndex(index);
                return;
            }
        }
        courseClassCombo.setSelectedItem(null);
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
        idField.setEnabled(!busy);
        courseClassCombo.setEnabled(!busy);
        filterCombo.setEnabled(!busy);
        titleField.setEnabled(!busy);
        deadlineField.setEnabled(!busy);
        descriptionArea.setEnabled(!busy);
        table.setEnabled(!busy);
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        showAllButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
    }

    private void showMutationResult(boolean changed, String success) {
        JOptionPane.showMessageDialog(this, siakad.util.IndonesianUi.translate(changed ? success : "No task changed (record not found or unchanged)."),
                "SIAKAD", changed ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void showError(Throwable exception) {
        Throwable cause = exception;
        while (cause instanceof ExecutionException && cause.getCause() != null) cause = cause.getCause();
        LOGGER.log(cause instanceof SQLException ? Level.SEVERE : Level.WARNING, "Task operation failed.", cause);
        String message = siakad.util.IndonesianUi.errorMessage(cause, "Operasi tugas tidak dapat diselesaikan.");
        JOptionPane.showMessageDialog(this, message,
                "Operasi Tugas Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private record RefreshData(List<CourseClass> classes, List<Task> tasks) { }
}
