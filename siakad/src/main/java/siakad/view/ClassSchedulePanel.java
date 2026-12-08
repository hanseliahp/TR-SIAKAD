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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.AcademicPeriod;
import siakad.model.ClassSchedule;
import siakad.model.Classroom;
import siakad.model.Course;
import siakad.model.CourseClass;
import siakad.model.Lecturer;
import siakad.model.TimeSlot;
import siakad.util.ValidationHelper;
import siakad.viewmodel.SchedulingViewModel;

public class ClassSchedulePanel extends JPanel {
    private final SchedulingViewModel viewModel = new SchedulingViewModel();
    private final JTextField classIdField = new JTextField();
    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JComboBox<Lecturer> lecturerCombo = new JComboBox<>();
    private final JComboBox<Classroom> classroomCombo = new JComboBox<>();
    private final JComboBox<AcademicPeriod> periodCombo = new JComboBox<>();
    private final JComboBox<CourseClass> scheduleClassCombo = new JComboBox<>();
    private final JComboBox<TimeSlot> timeCombo = new JComboBox<>();
    private final JButton addClassButton = new JButton("Add class");
    private final JButton updateClassButton = new JButton("Update class");
    private final JButton deleteClassButton = new JButton("Delete class");
    private final JButton refreshClassesButton = new JButton("Refresh");
    private final JButton addScheduleButton = new JButton("Add schedule");
    private final JButton updateScheduleButton = new JButton("Update selected schedule");
    private final JButton deleteScheduleButton = new JButton("Delete selected schedule");
    private final JButton refreshSchedulesButton = new JButton("Refresh");
    private Integer selectedScheduleClassId;
    private Integer selectedScheduleTimeId;
    private int activeTasks;

    private final DefaultTableModel classTableModel = new DefaultTableModel(
            new Object[]{"Class ID", "Course ID", "Lecturer ID", "Room ID", "Period ID"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable classTable = new JTable(classTableModel);
    private final DefaultTableModel scheduleTableModel = new DefaultTableModel(
            new Object[]{"Course Class ID", "Time Slot ID"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable scheduleTable = new JTable(scheduleTableModel);

    public ClassSchedulePanel() {
        super(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Course classes", buildClassesTab());
        tabs.addTab("Class schedules", buildSchedulesTab());
        add(tabs, BorderLayout.CENTER);
        configureRenderers();
        refreshAll();
    }

    private JPanel buildClassesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        classTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "Course class ID (manual)", classIdField);
        addField(form, "Course", courseCombo);
        addField(form, "Lecturer", lecturerCombo);
        addField(form, "Classroom", classroomCombo);
        addField(form, "Academic period", periodCombo);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(classTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(addClassButton);
        actions.add(updateClassButton);
        actions.add(deleteClassButton);
        actions.add(refreshClassesButton);
        panel.add(actions, BorderLayout.SOUTH);

        addClassButton.addActionListener(event -> saveCourseClass(false));
        updateClassButton.addActionListener(event -> saveCourseClass(true));
        deleteClassButton.addActionListener(event -> deleteCourseClass());
        refreshClassesButton.addActionListener(event -> refreshAll());
        classTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && classTable.getSelectedRow() >= 0) populateClassForm();
        });
        return panel;
    }

    private JPanel buildSchedulesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addField(form, "Course class", scheduleClassCombo);
        addField(form, "Time slot", timeCombo);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(addScheduleButton);
        actions.add(updateScheduleButton);
        actions.add(deleteScheduleButton);
        actions.add(refreshSchedulesButton);
        panel.add(actions, BorderLayout.SOUTH);

        addScheduleButton.addActionListener(event -> saveSchedule(false));
        updateScheduleButton.addActionListener(event -> saveSchedule(true));
        deleteScheduleButton.addActionListener(event -> deleteSchedule());
        refreshSchedulesButton.addActionListener(event -> refreshAll());
        scheduleTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && scheduleTable.getSelectedRow() >= 0) populateScheduleForm();
        });
        return panel;
    }

    private void configureRenderers() {
        courseCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Course course) setText(course.getId() + " - " + course.getCode() + " - " + course.getName());
                return this;
            }
        });
        lecturerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Lecturer lecturer) setText(lecturer.getId() + " - " + lecturer.getNip() + " - " + lecturer.getName());
                return this;
            }
        });
        classroomCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Classroom classroom) setText(classroom.getId() + " - " + classroom.getCode() + " - " + classroom.getBuilding());
                return this;
            }
        });
        periodCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof AcademicPeriod period) setText(period.getId() + " - " + period.getAcademicYear() + " / " + period.getSemester());
                return this;
            }
        });
        scheduleClassCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof CourseClass courseClass) setText("Course class " + courseClass.getId());
                return this;
            }
        });
        timeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof TimeSlot time) setText(time.getId() + " - " + time.getDay() + " " + time.getStartTime() + "-" + time.getEndTime());
                return this;
            }
        });
    }

    private void refreshAll() {
        selectedScheduleClassId = null;
        selectedScheduleTimeId = null;
        runAsync(() -> new RefreshData(viewModel.findCourses(), viewModel.findLecturers(),
                viewModel.findClassrooms(), viewModel.findAcademicPeriods(), viewModel.findTimeSlots(),
                viewModel.findCourseClasses(), viewModel.findSchedules()), this::showRefreshData);
    }

    private void showRefreshData(RefreshData data) {
        courseCombo.setModel(new DefaultComboBoxModel<>(data.courses().toArray(Course[]::new)));
        lecturerCombo.setModel(new DefaultComboBoxModel<>(data.lecturers().toArray(Lecturer[]::new)));
        classroomCombo.setModel(new DefaultComboBoxModel<>(data.classrooms().toArray(Classroom[]::new)));
        periodCombo.setModel(new DefaultComboBoxModel<>(data.periods().toArray(AcademicPeriod[]::new)));
        timeCombo.setModel(new DefaultComboBoxModel<>(data.times().toArray(TimeSlot[]::new)));
        scheduleClassCombo.setModel(new DefaultComboBoxModel<>(data.courseClasses().toArray(CourseClass[]::new)));
        showCourseClasses(data.courseClasses());
        showSchedules(data.schedules());
    }

    private void saveCourseClass(boolean update) {
        final CourseClass value;
        try {
            Course course = selected(courseCombo, "course");
            Lecturer lecturer = selected(lecturerCombo, "lecturer");
            Classroom classroom = selected(classroomCombo, "classroom");
            AcademicPeriod period = selected(periodCombo, "academic period");
            value = new CourseClass(parseId(classIdField), course.getId(), lecturer.getId(), classroom.getId(), period.getId());
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.updateCourseClass(value) : viewModel.insertCourseClass(value), changed -> {
            mutationResult(changed, update ? "Course class updated." : "Course class added.");
            refreshAll();
        });
    }

    private void deleteCourseClass() {
        final int id;
        try {
            id = parseId(classIdField);
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete course class ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.deleteCourseClass(id), changed -> {
            mutationResult(changed, "Course class deleted.");
            refreshAll();
        });
    }

    private void saveSchedule(boolean update) {
        final ClassSchedule value;
        final Integer oldClassId;
        final Integer oldTimeId;
        try {
            CourseClass courseClass = selected(scheduleClassCombo, "course class");
            TimeSlot time = selected(timeCombo, "time slot");
            value = new ClassSchedule(courseClass.getId(), time.getId());
            oldClassId = update ? selectedScheduleClassId : null;
            oldTimeId = update ? selectedScheduleTimeId : null;
            if (update && (oldClassId == null || oldTimeId == null)) {
                throw new IllegalArgumentException("Select an existing schedule row before updating.");
            }
        } catch (IllegalArgumentException exception) {
            showError(exception);
            return;
        }
        runAsync(() -> update ? viewModel.updateSchedule(oldClassId, oldTimeId, value) : viewModel.insertSchedule(value), changed -> {
            mutationResult(changed, update ? "Schedule updated." : "Schedule added.");
            refreshAll();
        });
    }

    private void deleteSchedule() {
        final Integer classId = selectedScheduleClassId;
        final Integer timeId = selectedScheduleTimeId;
        if (classId == null || timeId == null) {
            showError(new IllegalArgumentException("Select a schedule row before deleting."));
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected class schedule?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> viewModel.deleteSchedule(classId, timeId), changed -> {
            mutationResult(changed, "Schedule deleted.");
            selectedScheduleClassId = null;
            selectedScheduleTimeId = null;
            refreshAll();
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
        classIdField.setEnabled(!busy);
        courseCombo.setEnabled(!busy);
        lecturerCombo.setEnabled(!busy);
        classroomCombo.setEnabled(!busy);
        periodCombo.setEnabled(!busy);
        scheduleClassCombo.setEnabled(!busy);
        timeCombo.setEnabled(!busy);
        addClassButton.setEnabled(!busy);
        updateClassButton.setEnabled(!busy);
        deleteClassButton.setEnabled(!busy);
        refreshClassesButton.setEnabled(!busy);
        addScheduleButton.setEnabled(!busy);
        updateScheduleButton.setEnabled(!busy);
        deleteScheduleButton.setEnabled(!busy);
        refreshSchedulesButton.setEnabled(!busy);
        classTable.setEnabled(!busy);
        scheduleTable.setEnabled(!busy);
    }

    private void showCourseClasses(List<CourseClass> classes) {
        classTableModel.setRowCount(0);
        for (CourseClass value : classes) {
            classTableModel.addRow(new Object[]{value.getId(), value.getCourseId(), value.getLecturerId(),
                value.getClassroomId(), value.getAcademicPeriodId()});
        }
    }

    private void showSchedules(List<ClassSchedule> schedules) {
        scheduleTableModel.setRowCount(0);
        for (ClassSchedule value : schedules) scheduleTableModel.addRow(new Object[]{value.getCourseClassId(), value.getTimeSlotId()});
    }

    private void populateClassForm() {
        int row = classTable.convertRowIndexToModel(classTable.getSelectedRow());
        classIdField.setText(String.valueOf(classTableModel.getValueAt(row, 0)));
        selectById(courseCombo, (Integer) classTableModel.getValueAt(row, 1), Course::getId);
        selectById(lecturerCombo, (Integer) classTableModel.getValueAt(row, 2), Lecturer::getId);
        selectById(classroomCombo, (Integer) classTableModel.getValueAt(row, 3), Classroom::getId);
        selectById(periodCombo, (Integer) classTableModel.getValueAt(row, 4), AcademicPeriod::getId);
    }

    private void populateScheduleForm() {
        int row = scheduleTable.convertRowIndexToModel(scheduleTable.getSelectedRow());
        selectedScheduleClassId = (Integer) scheduleTableModel.getValueAt(row, 0);
        selectedScheduleTimeId = (Integer) scheduleTableModel.getValueAt(row, 1);
        selectById(scheduleClassCombo, selectedScheduleClassId, CourseClass::getId);
        selectById(timeCombo, selectedScheduleTimeId, TimeSlot::getId);
    }

    private <T> void selectById(JComboBox<T> combo, Integer id, java.util.function.ToIntFunction<T> idGetter) {
        for (int index = 0; index < combo.getItemCount(); index++) {
            if (id != null && idGetter.applyAsInt(combo.getItemAt(index)) == id) {
                combo.setSelectedIndex(index);
                return;
            }
        }
        combo.setSelectedItem(null);
    }

    private static <T> T selected(JComboBox<T> combo, String label) {
        int index = combo.getSelectedIndex();
        if (index < 0) throw new IllegalArgumentException("Select a valid " + label + ".");
        return combo.getItemAt(index);
    }

    private static int parseId(JTextField field) {
        String value = field.getText().trim();
        if (!ValidationHelper.isValidInteger(value)) throw new IllegalArgumentException("ID must be an integer.");
        return Integer.parseInt(value);
    }

    private static void addField(JPanel panel, String label, java.awt.Component component) {
        panel.add(new JLabel(label));
        panel.add(component);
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

    private record RefreshData(List<Course> courses, List<Lecturer> lecturers, List<Classroom> classrooms,
            List<AcademicPeriod> periods, List<TimeSlot> times, List<CourseClass> courseClasses,
            List<ClassSchedule> schedules) { }
}
