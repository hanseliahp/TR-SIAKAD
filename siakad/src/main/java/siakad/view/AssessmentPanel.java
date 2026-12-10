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
    private List<GradeEntry> entries = List.of();

    public AssessmentPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEADING));
        selectors.add(new JLabel("Periode Akademik:"));
        selectors.add(periodBox);
        selectors.add(new JLabel("Kelas:"));
        selectors.add(classBox);
        JButton loadButton = new JButton("Muat Peserta");
        loadButton.addActionListener(event -> loadStudents());
        selectors.add(loadButton);
        add(selectors, BorderLayout.NORTH);

        JComboBox<String> gradeEditor = new JComboBox<>(new String[]{"", "A", "AB", "B", "BC", "C", "D", "E"});
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(gradeEditor));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        JButton suggestButton = new JButton("Saran dari Rata-rata Tugas");
        suggestButton.addActionListener(event -> suggestGrades());
        actions.add(suggestButton);
        JButton saveButton = new JButton("Simpan Semua");
        saveButton.addActionListener(event -> saveGrades());
        actions.add(saveButton);
        add(actions, BorderLayout.SOUTH);

        periodBox.addActionListener(event -> loadClasses());
        loadPeriods();
    }

    private void loadPeriods() {
        try {
            periodBox.removeAllItems();
            for (AcademicPeriod period : viewModel.findAcademicPeriods()) periodBox.addItem(new PeriodOption(period));
            if (periodBox.getItemCount() == 0) {
                classBox.removeAllItems();
                showMessage("Periode akademik tidak ditemukan.", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException exception) {
            reportFailure("Gagal memuat periode akademik.", exception);
        }
    }

    private void loadClasses() {
        PeriodOption period = (PeriodOption) periodBox.getSelectedItem();
        classBox.removeAllItems();
        tableModel.setRowCount(0);
        entries = List.of();
        if (period == null) return;
        try {
            for (CourseClass courseClass : viewModel.findClasses(period.period().getId())) {
                classBox.addItem(new ClassOption(courseClass));
            }
        } catch (SQLException | IllegalArgumentException exception) {
            reportFailure("Gagal memuat kelas pada periode yang dipilih.", exception);
        }
    }

    private void loadStudents() {
        ClassOption selectedClass = (ClassOption) classBox.getSelectedItem();
        if (selectedClass == null) {
            showMessage("Pilih kelas terlebih dahulu.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            entries = viewModel.findStudents(selectedClass.courseClass().getId());
            tableModel.setRowCount(0);
            for (GradeEntry entry : entries) {
                tableModel.addRow(new Object[]{entry.nim(), entry.studentName(),
                    entry.taskAverage() == null ? "Belum ada nilai tugas" : String.format("%.2f", entry.taskAverage()),
                    entry.finalGrade() == null ? "" : entry.finalGrade()});
            }
            if (entries.isEmpty()) showMessage("Belum ada mahasiswa terdaftar pada kelas ini.", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | IllegalArgumentException exception) {
            reportFailure("Gagal memuat peserta kelas.", exception);
        }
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
        try {
            viewModel.saveAll(selectedClass.courseClass().getId(), entries, grades);
            showMessage("Seluruh nilai berhasil disimpan.", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | IllegalArgumentException exception) {
            reportFailure("Gagal menyimpan nilai.", exception);
        }
    }

    private void reportFailure(String message, Exception exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        showMessage(message + " " + exception.getMessage(), JOptionPane.ERROR_MESSAGE);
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
