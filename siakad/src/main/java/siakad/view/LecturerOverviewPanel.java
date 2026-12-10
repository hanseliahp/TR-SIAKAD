package siakad.view;

import java.sql.SQLException;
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
import siakad.model.ClassSchedule;
import siakad.model.CourseClass;
import siakad.model.EnrollmentRow;
import siakad.model.Lecturer;
import siakad.viewmodel.EnrollmentViewModel;
import siakad.viewmodel.LecturerViewModel;

public final class LecturerOverviewPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(LecturerOverviewPanel.class.getName());

    public enum Section { PROFILE, CLASSES, SCHEDULES }

    private final LecturerViewModel viewModel = new LecturerViewModel();
    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable table = new JTable(tableModel);

    public LecturerOverviewPanel(Section section) {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        switch (section) {
            case PROFILE -> showProfile();
            case CLASSES -> showClasses();
            case SCHEDULES -> showSchedules();
        }
    }

    private void showProfile() {
        JLabel loading = new JLabel("Memuat profil dosen...");
        add(loading, java.awt.BorderLayout.NORTH);
        runAsync(viewModel::findOwnProfile, lecturer -> {
            JPanel profile = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
            profile.add(new JLabel("NIP"));
            profile.add(new JLabel(lecturer.getNip()));
            profile.add(new JLabel("Nama"));
            profile.add(new JLabel(lecturer.getName()));
            removeAll();
            add(profile, java.awt.BorderLayout.NORTH);
            revalidate();
            repaint();
        });
    }

    private void showClasses() {
        add(new JLabel("Kelas yang ditugaskan kepada akun dosen aktif."), java.awt.BorderLayout.NORTH);
        tableModel.setColumnIdentifiers(new Object[]{"ID Kelas", "ID Mata Kuliah", "ID Ruang", "ID Periode"});
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        runAsync(viewModel::findAssignedClasses, classes -> {
            tableModel.setRowCount(0);
            for (CourseClass courseClass : classes) {
                tableModel.addRow(new Object[]{courseClass.getId(), courseClass.getCourseId(),
                    courseClass.getClassroomId(), courseClass.getAcademicPeriodId()});
            }
        });
    }

    private void showSchedules() {
        add(new JLabel("Jadwal untuk kelas yang diampu dosen aktif."), java.awt.BorderLayout.NORTH);
        tableModel.setColumnIdentifiers(new Object[]{"Mata Kuliah", "ID Kelas", "Hari", "Waktu", "Keterangan"});
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        runAsync(this::loadScheduleRows, rows -> {
            tableModel.setRowCount(0);
            for (ScheduleDisplay row : rows) {
                tableModel.addRow(new Object[]{row.course(), row.classId(), row.day(), row.time(), row.note()});
            }
        });
    }

    private List<ScheduleDisplay> loadScheduleRows() throws SQLException {
        List<ClassSchedule> schedules = viewModel.findTeachingSchedules();
        Map<Integer, CourseClass> assignedClasses = new LinkedHashMap<>();
        for (CourseClass courseClass : viewModel.findAssignedClasses()) {
            assignedClasses.put(courseClass.getId(), courseClass);
        }
        EnrollmentViewModel enrollmentViewModel = new EnrollmentViewModel();
        Map<Integer, List<EnrollmentRow>> rosters = new LinkedHashMap<>();
        Map<String, ScheduleDisplay> rows = new LinkedHashMap<>();
        for (ClassSchedule schedule : schedules) {
            CourseClass courseClass = assignedClasses.get(schedule.getCourseClassId());
            if (courseClass == null) continue;
            if (!rosters.containsKey(courseClass.getId())) {
                rosters.put(courseClass.getId(), enrollmentViewModel.findRosterForClass(courseClass.getId()));
            }
            List<EnrollmentRow> roster = rosters.get(courseClass.getId());
            boolean hasDetails = false;
            for (EnrollmentRow enrollment : roster) {
                if (enrollment.day() == null || enrollment.startTime() == null || enrollment.endTime() == null) continue;
                String course = enrollment.courseCode() + " - " + enrollment.courseName();
                String time = String.valueOf(enrollment.startTime()) + " - " + String.valueOf(enrollment.endTime());
                ScheduleDisplay row = new ScheduleDisplay(course, courseClass.getId(), enrollment.day(), time, "");
                rows.putIfAbsent(courseClass.getId() + "|" + row.day() + "|" + time, row);
                hasDetails = true;
            }
            if (!hasDetails) {
                String course = "Mata kuliah #" + courseClass.getCourseId();
                ScheduleDisplay row = new ScheduleDisplay(course, courseClass.getId(), "-", "-",
                        "Detail hari dan waktu tidak tersedia; ID slot " + schedule.getTimeSlotId());
                rows.putIfAbsent(courseClass.getId() + "|" + schedule.getTimeSlotId(), row);
            }
        }
        return List.copyOf(rows.values());
    }

    private record ScheduleDisplay(String course, int classId, String day, String time, String note) { }

    private <T> void runAsync(java.util.concurrent.Callable<T> operation,
            java.util.function.Consumer<T> onSuccess) {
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
                }
            }
        }.execute();
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Lecturer information could not be loaded.", exception);
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Informasi dosen tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
