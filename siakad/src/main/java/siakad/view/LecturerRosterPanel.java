package siakad.view;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.CourseClass;
import siakad.model.EnrollmentRow;
import siakad.viewmodel.EnrollmentViewModel;
import siakad.viewmodel.LecturerViewModel;

public final class LecturerRosterPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(LecturerRosterPanel.class.getName());

    private final LecturerViewModel lecturerViewModel = new LecturerViewModel();
    private final EnrollmentViewModel enrollmentViewModel = new EnrollmentViewModel();
    private final JComboBox<CourseClass> classBox = new JComboBox<>();
    private final JButton loadButton = new JButton("Muat Peserta");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"NIM", "Nama Mahasiswa", "Kode Mata Kuliah", "Mata Kuliah", "Hari", "Mulai", "Selesai", "Nilai"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private boolean initializingClasses;

    public LecturerRosterPanel() {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel filter = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));
        filter.add(new JLabel("Kelas:"));
        filter.add(classBox);
        filter.add(loadButton);
        add(filter, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        classBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof CourseClass courseClass
                        ? "Kelas #" + courseClass.getId() : "Pilih kelas");
                return this;
            }
        });
        classBox.addActionListener(event -> {
            if (!initializingClasses) loadRoster();
        });
        loadButton.addActionListener(event -> loadRoster());
        loadAssignedClasses();
    }

    private void loadAssignedClasses() {
        setBusy(true);
        runAsync(lecturerViewModel::findAssignedClasses, classes -> {
            initializingClasses = true;
            classBox.removeAllItems();
            for (CourseClass courseClass : classes) classBox.addItem(courseClass);
            initializingClasses = false;
            setBusy(false);
            if (classes.isEmpty()) tableModel.setRowCount(0);
            else loadRoster();
        });
    }

    private void loadRoster() {
        CourseClass courseClass = (CourseClass) classBox.getSelectedItem();
        if (courseClass == null) {
            tableModel.setRowCount(0);
            return;
        }
        int classId = courseClass.getId();
        setBusy(true);
        runAsync(() -> enrollmentViewModel.findRosterForClass(classId), rows -> {
            tableModel.setRowCount(0);
            Set<Integer> displayedRegistrations = new HashSet<>();
            for (EnrollmentRow row : rows) {
                if (!displayedRegistrations.add(row.registrationId())) continue;
                tableModel.addRow(new Object[]{row.nim(), row.studentName(), row.courseCode(), row.courseName(),
                    row.day(), row.startTime(), row.endTime(), row.grade()});
            }
            setBusy(false);
        });
    }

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
                    setBusy(false);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        classBox.setEnabled(!busy);
        loadButton.setEnabled(!busy);
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Lecturer roster could not be loaded.", exception);
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "Peserta kelas tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
