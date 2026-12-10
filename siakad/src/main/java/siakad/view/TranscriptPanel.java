package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import siakad.model.AcademicPeriod;
import siakad.model.Grade;
import siakad.model.Student;
import siakad.model.TranscriptEntry;
import siakad.model.TranscriptSummary;
import siakad.viewmodel.TranscriptViewModel;

public class TranscriptPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(TranscriptPanel.class.getName());
    private final TranscriptViewModel viewModel = new TranscriptViewModel();
    private final JComboBox<StudentOption> studentBox = new JComboBox<>();
    private final JComboBox<PeriodOption> periodBox = new JComboBox<>();
    private final JLabel semesterIndexLabel = new JLabel("IP Semester: -");
    private final JLabel cumulativeIndexLabel = new JLabel("IPK: -");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Kode MK", "Nama Mata Kuliah", "SKS", "Nilai Huruf", "Bobot"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public TranscriptPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEADING));
        selectors.add(new JLabel("Mahasiswa:"));
        selectors.add(studentBox);
        selectors.add(new JLabel("Periode:"));
        selectors.add(periodBox);
        JButton loadButton = new JButton("Tampilkan KHS");
        loadButton.addActionListener(event -> loadTranscript());
        selectors.add(loadButton);
        add(selectors, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEADING));
        summary.add(semesterIndexLabel);
        summary.add(cumulativeIndexLabel);
        add(summary, BorderLayout.SOUTH);
        loadOptions();
    }

    private void loadOptions() {
        try {
            studentBox.removeAllItems();
            for (Student student : viewModel.findStudents()) studentBox.addItem(new StudentOption(student));
            periodBox.removeAllItems();
            periodBox.addItem(new PeriodOption(null, "Semua Periode"));
            for (AcademicPeriod period : viewModel.findAcademicPeriods()) {
                periodBox.addItem(new PeriodOption(period.getId(), period.getAcademicYear() + " - " + period.getSemester()));
            }
        } catch (SQLException exception) {
            reportFailure("Gagal memuat pilihan mahasiswa dan periode.", exception);
        }
    }

    private void loadTranscript() {
        StudentOption student = (StudentOption) studentBox.getSelectedItem();
        PeriodOption period = (PeriodOption) periodBox.getSelectedItem();
        if (student == null || period == null) {
            showMessage("Pilih mahasiswa dan periode.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            TranscriptSummary summary = viewModel.load(student.student().getId(), period.id());
            tableModel.setRowCount(0);
            for (TranscriptEntry entry : summary.entries()) {
                double weight = Grade.fromCode(entry.grade()).orElseThrow().getWeight();
                tableModel.addRow(new Object[]{entry.courseCode(), entry.courseName(), entry.credits(),
                    entry.grade(), String.format("%.1f", weight)});
            }
            semesterIndexLabel.setText(period.id() == null ? "IP Semester: -"
                    : String.format("IP Semester: %.2f", summary.semesterIndex()));
            cumulativeIndexLabel.setText(String.format("IPK: %.2f", summary.cumulativeIndex()));
            if (summary.entries().isEmpty()) showMessage("Belum ada mata kuliah bernilai pada pilihan ini.", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | IllegalArgumentException exception) {
            reportFailure("Gagal memuat KHS.", exception);
        }
    }

    private void reportFailure(String message, Exception exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        showMessage(message + " " + exception.getMessage(), JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "KHS / Transkrip", type);
    }

    private record StudentOption(Student student) {
        @Override public String toString() { return student.getNim() + " - " + student.getName(); }
    }

    private record PeriodOption(Integer id, String label) {
        @Override public String toString() { return label; }
    }
}
