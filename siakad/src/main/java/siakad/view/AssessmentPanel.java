package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import siakad.model.AcademicPeriod;
import siakad.model.CourseClass;
import siakad.model.Grade;
import siakad.model.GradeEntry;
import siakad.viewmodel.AssessmentViewModel;

public class AssessmentPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(AssessmentPanel.class.getName());
    private final AssessmentViewModel viewModel = new AssessmentViewModel();
    private final JComboBox<PeriodOption> periodBox = new JComboBox<>();
    private final JComboBox<ClassOption> classBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"NIM", "Nama Mahasiswa", "Rata-rata Tugas", "Nilai Huruf"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column == 3; }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton loadButton = new JButton("Muat Peserta");
    private final JButton suggestButton = new JButton("Saran dari Rata-rata Tugas");
    private final JButton saveButton = new JButton("Simpan Semua");
    private List<GradeEntry> entries = List.of();
    private int activeTasks;

    public AssessmentPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEADING));
        selectors.add(new JLabel("Periode Akademik:"));
        selectors.add(periodBox);
        selectors.add(new JLabel("Kelas:"));
        selectors.add(classBox);
        loadButton.addActionListener(event -> loadStudents());
        selectors.add(loadButton);
        add(selectors, BorderLayout.NORTH);

        JComboBox<String> gradeEditor = new JComboBox<>(new String[]{"", "A", "AB", "B", "BC", "C", "D", "E"});
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(gradeEditor));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        suggestButton.addActionListener(event -> suggestGrades());
        actions.add(suggestButton);
        saveButton.addActionListener(event -> saveGrades());
        actions.add(saveButton);
        add(actions, BorderLayout.SOUTH);

        periodBox.addActionListener(event -> loadClasses());
        loadPeriods();
    }

    private void loadPeriods() {
        runAsync(viewModel::findAcademicPeriods, periods -> {
            periodBox.removeAllItems();
            for (AcademicPeriod period : periods) periodBox.addItem(new PeriodOption(period));
            if (periodBox.getItemCount() == 0) {
                classBox.removeAllItems();
                showMessage("Periode akademik tidak ditemukan.", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void loadClasses() {
        PeriodOption period = (PeriodOption) periodBox.getSelectedItem();
        classBox.removeAllItems();
        tableModel.setRowCount(0);
        entries = List.of();
        if (period == null) return;
        int periodId = period.period().getId();
        runAsync(() -> viewModel.findClasses(periodId), classes -> {
            for (CourseClass courseClass : classes) classBox.addItem(new ClassOption(courseClass));
        });
    }

    private void loadStudents() {
        ClassOption selectedClass = (ClassOption) classBox.getSelectedItem();
        if (selectedClass == null) {
            showMessage("Pilih kelas terlebih dahulu.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int classId = selectedClass.courseClass().getId();
        runAsync(() -> viewModel.findStudents(classId), loadedEntries -> {
            entries = loadedEntries;
            tableModel.setRowCount(0);
            for (GradeEntry entry : entries) {
                tableModel.addRow(new Object[]{entry.nim(), entry.studentName(),
                    entry.taskAverage() == null ? "Belum ada nilai tugas" : String.format("%.2f", entry.taskAverage()),
                    entry.finalGrade() == null ? "" : entry.finalGrade()});
            }
            if (entries.isEmpty()) showMessage("Belum ada mahasiswa terdaftar pada kelas ini.", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void suggestGrades() {
        for (int row = 0; row < entries.size(); row++) {
            Double average = entries.get(row).taskAverage();
            if (average != null) tableModel.setValueAt(Grade.suggestFromTaskAverage(average).name(), row, 3);
        }
    }

    private void saveGrades() {
        ClassOption selectedClass = (ClassOption) classBox.getSelectedItem();
        if (selectedClass == null || entries.isEmpty()) {
            showMessage("Tidak ada nilai untuk disimpan.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        List<String> grades = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Object grade = tableModel.getValueAt(row, 3);
            grades.add(grade == null ? null : grade.toString());
        }
        int classId = selectedClass.courseClass().getId();
        runAsync(() -> {
            viewModel.saveAll(classId, entries, grades);
            return Boolean.TRUE;
        }, saved -> showMessage("Seluruh nilai berhasil disimpan.", JOptionPane.INFORMATION_MESSAGE));
    }

    private <T> void runAsync(java.util.concurrent.Callable<T> operation,
            java.util.function.Consumer<T> onSuccess) {
        if (activeTasks++ == 0) setBusy(true);
        new javax.swing.SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return operation.call(); }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (java.util.concurrent.ExecutionException exception) {
                    showError(exception.getCause());
                } finally {
                    activeTasks--;
                    setBusy(activeTasks > 0);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        periodBox.setEnabled(!busy);
        classBox.setEnabled(!busy);
        table.setEnabled(!busy);
        loadButton.setEnabled(!busy);
        suggestButton.setEnabled(!busy);
        saveButton.setEnabled(!busy);
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Assessment operation failed.", exception);
        showMessage(siakad.util.IndonesianUi.errorMessage(exception,
                "Operasi penilaian tidak dapat diselesaikan."), JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Penilaian", type);
    }

    private record PeriodOption(AcademicPeriod period) {
        @Override public String toString() {
            return period.getAcademicYear() + " - " + period.getSemester() + (period.isActive() ? " (Aktif)" : "");
        }
    }

    private record ClassOption(CourseClass courseClass) {
        @Override public String toString() { return "Kelas #" + courseClass.getId(); }
    }
}
