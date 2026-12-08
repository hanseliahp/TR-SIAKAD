package siakad.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.AcademicPeriod;
import siakad.model.Classroom;
import siakad.model.Faculty;
import siakad.model.StudyProgram;
import siakad.model.TimeSlot;
import siakad.util.ValidationHelper;
import siakad.viewmodel.AcademicMasterViewModel;

public class MasterDataPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(MasterDataPanel.class.getName());
    private final AcademicMasterViewModel viewModel = new AcademicMasterViewModel();
    private final Map<Component, Kind> pendingTabs = new HashMap<>();

    public MasterDataPanel() {
        super(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        addLazyTab(tabs, "Faculties", Kind.FACULTY);
        addLazyTab(tabs, "Study programs", Kind.STUDY_PROGRAM);
        addLazyTab(tabs, "Classrooms", Kind.CLASSROOM);
        addLazyTab(tabs, "Academic periods", Kind.PERIOD);
        addLazyTab(tabs, "Time slots", Kind.TIME_SLOT);
        tabs.addChangeListener(event -> initializeSelectedTab(tabs));
        add(tabs, BorderLayout.CENTER);
        initializeSelectedTab(tabs);
    }

    private void addLazyTab(JTabbedPane tabs, String title, Kind kind) {
        JPanel placeholder = new JPanel(new BorderLayout());
        placeholder.add(new JLabel("Panel will load when selected.", SwingConstants.CENTER), BorderLayout.CENTER);
        tabs.addTab(title, placeholder);
        pendingTabs.put(placeholder, kind);
    }

    private void initializeSelectedTab(JTabbedPane tabs) {
        Component placeholder = tabs.getSelectedComponent();
        Kind kind = pendingTabs.get(placeholder);
        if (kind == null) return;

        int index = tabs.getSelectedIndex();
        String title = tabs.getTitleAt(index);
        try {
            MasterTab panel = new MasterTab(kind);
            pendingTabs.remove(placeholder);
            tabs.setComponentAt(index, panel);
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Could not initialize the " + title + " panel.", exception);
            JOptionPane.showMessageDialog(this,
                    "Could not initialize the " + title + " panel: " + exception.getMessage()
                            + ". Select another tab and return to retry.",
                    "Panel initialization failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private enum Kind { FACULTY, STUDY_PROGRAM, CLASSROOM, PERIOD, TIME_SLOT }

    private final class MasterTab extends JPanel {
        private final Kind kind;
        private final List<JTextField> fields = new ArrayList<>();
        private final JTextField searchField = new JTextField(14);
        private final JButton searchButton = new JButton("Search");
        private final JButton addButton = new JButton("Add");
        private final JButton updateButton = new JButton("Update");
        private final JButton deleteButton = new JButton("Delete");
        private final JButton refreshButton = new JButton("Refresh");
        private int activeTasks;
        private final DefaultTableModel tableModel;
        private final JTable table;

        private MasterTab(Kind kind) {
            super(new BorderLayout(8, 8));
            this.kind = kind;
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            String[] labels = fieldLabels(kind);
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
            for (String label : labels) {
                JTextField field = new JTextField();
                fields.add(field);
                form.add(new JLabel(label));
                form.add(field);
            }
            add(form, BorderLayout.NORTH);
            tableModel = new DefaultTableModel(columnNames(kind), 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            table = new JTable(tableModel);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            actions.add(new JLabel("Search:"));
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
            final Callable<Boolean> operation;
            try {
                int id = parseInt(field(0), "ID");
                operation = switch (kind) {
                    case FACULTY -> {
                        Faculty value = new Faculty(id, parseInt(field(1), "Faculty code"), field(2).getText().trim());
                        yield () -> update ? viewModel.updateFaculty(value) : viewModel.insertFaculty(value);
                    }
                    case STUDY_PROGRAM -> {
                        StudyProgram value = new StudyProgram(id, parseInt(field(1), "Program code"),
                                field(2).getText().trim(), parseOptionalInt(field(3), "Faculty ID"), parseInt(field(4), "Cost per SKS"));
                        yield () -> update ? viewModel.updateStudyProgram(value) : viewModel.insertStudyProgram(value);
                    }
                    case CLASSROOM -> {
                        Classroom value = new Classroom(id, field(1).getText().trim(), field(2).getText().trim());
                        yield () -> update ? viewModel.updateClassroom(value) : viewModel.insertClassroom(value);
                    }
                    case PERIOD -> {
                        AcademicPeriod value = new AcademicPeriod(id, field(1).getText().trim(), field(2).getText().trim());
                        yield () -> update ? viewModel.updateAcademicPeriod(value) : viewModel.insertAcademicPeriod(value);
                    }
                    case TIME_SLOT -> {
                        TimeSlot value = new TimeSlot(id, field(1).getText().trim(), parseTime(field(2), "Start time"), parseTime(field(3), "End time"));
                        yield () -> update ? viewModel.updateTimeSlot(value) : viewModel.insertTimeSlot(value);
                    }
                };
            } catch (IllegalArgumentException exception) {
                showError(exception);
                return;
            }
            runAsync(operation, changed -> {
                mutationResult(changed, update ? "Record updated." : "Record added.");
                reload();
            });
        }

        private void deleteSelected() {
            final int id;
            try {
                id = parseInt(field(0), "ID");
            } catch (IllegalArgumentException exception) {
                showError(exception);
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Delete record ID " + id + "?", "Confirm delete",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            Callable<Boolean> operation = switch (kind) {
                case FACULTY -> () -> viewModel.deleteFaculty(id);
                case STUDY_PROGRAM -> () -> viewModel.deleteStudyProgram(id);
                case CLASSROOM -> () -> viewModel.deleteClassroom(id);
                case PERIOD -> () -> viewModel.deleteAcademicPeriod(id);
                case TIME_SLOT -> () -> viewModel.deleteTimeSlot(id);
            };
            runAsync(operation, deleted -> {
                mutationResult(deleted, "Record deleted.");
                reload();
            });
        }

        private void search() {
            String keyword = searchField.getText().trim();
            runAsync(findRows(keyword), this::showRows);
        }

        private void reload() {
            runAsync(findRows(""), this::showRows);
        }

        private Callable<List<?>> findRows(String keyword) {
            boolean all = keyword.isEmpty();
            return switch (kind) {
                case FACULTY -> () -> all ? viewModel.findFaculties() : viewModel.searchFaculties(keyword);
                case STUDY_PROGRAM -> () -> all ? viewModel.findStudyPrograms() : viewModel.searchStudyPrograms(keyword);
                case CLASSROOM -> () -> all ? viewModel.findClassrooms() : viewModel.searchClassrooms(keyword);
                case PERIOD -> () -> all ? viewModel.findAcademicPeriods() : viewModel.searchAcademicPeriods(keyword);
                case TIME_SLOT -> () -> all ? viewModel.findTimeSlots() : viewModel.searchTimeSlots(keyword);
            };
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
            fields.forEach(field -> field.setEnabled(!busy));
            searchField.setEnabled(!busy);
            searchButton.setEnabled(!busy);
            addButton.setEnabled(!busy);
            updateButton.setEnabled(!busy);
            deleteButton.setEnabled(!busy);
            refreshButton.setEnabled(!busy);
            table.setEnabled(!busy);
        }

        private void showRows(List<?> rows) {
            tableModel.setRowCount(0);
            for (Object value : rows) tableModel.addRow(rowValues(value));
        }

        private Object[] rowValues(Object value) {
            return switch (kind) {
                case FACULTY -> {
                    Faculty faculty = (Faculty) value;
                    yield new Object[]{faculty.getId(), faculty.getFacultyCode(), faculty.getName()};
                }
                case STUDY_PROGRAM -> {
                    StudyProgram program = (StudyProgram) value;
                    yield new Object[]{program.getId(), program.getProgramCode(), program.getName(), program.getFacultyId(), program.getCostPerCredit()};
                }
                case CLASSROOM -> {
                    Classroom classroom = (Classroom) value;
                    yield new Object[]{classroom.getId(), classroom.getCode(), classroom.getBuilding()};
                }
                case PERIOD -> {
                    AcademicPeriod period = (AcademicPeriod) value;
                    yield new Object[]{period.getId(), period.getAcademicYear(), period.getSemester()};
                }
                case TIME_SLOT -> {
                    TimeSlot slot = (TimeSlot) value;
                    yield new Object[]{slot.getId(), slot.getDay(), slot.getStartTime(), slot.getEndTime()};
                }
            };
        }

        private void populateForm() {
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            for (int column = 0; column < fields.size(); column++) {
                Object value = tableModel.getValueAt(row, column);
                fields.get(column).setText(value == null ? "" : String.valueOf(value));
            }
        }

        private JTextField field(int index) { return fields.get(index); }

        private String[] fieldLabels(Kind tabKind) {
            return switch (tabKind) {
                case FACULTY -> new String[]{"ID (manual)", "Faculty code (integer)", "Name"};
                case STUDY_PROGRAM -> new String[]{"ID (manual)", "Program code (integer)", "Name", "Faculty ID (optional)", "Cost per SKS"};
                case CLASSROOM -> new String[]{"ID (manual)", "Room code", "Building"};
                case PERIOD -> new String[]{"ID (manual)", "Academic year", "Semester"};
                case TIME_SLOT -> new String[]{"ID (manual)", "Day", "Start (HH:mm:ss)", "End (HH:mm:ss)"};
            };
        }

        private String[] columnNames(Kind tabKind) {
            return switch (tabKind) {
                case FACULTY -> new String[]{"ID", "Faculty code", "Name"};
                case STUDY_PROGRAM -> new String[]{"ID", "Program code", "Name", "Faculty ID", "Cost per SKS"};
                case CLASSROOM -> new String[]{"ID", "Room code", "Building"};
                case PERIOD -> new String[]{"ID", "Academic year", "Semester"};
                case TIME_SLOT -> new String[]{"ID", "Day", "Start", "End"};
            };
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

        private LocalTime parseTime(JTextField field, String label) {
            try {
                return LocalTime.parse(field.getText().trim());
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException(label + " must use HH:mm or HH:mm:ss format.", exception);
            }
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
}
