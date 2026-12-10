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
    private final JButton loadButton = new JButton("Tampilkan KHS");
    private final JLabel semesterIndexLabel = new JLabel("IP Semester: -");
    private final JLabel cumulativeIndexLabel = new JLabel("IPK: -");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Kode MK", "Nama Mata Kuliah", "SKS", "Nilai Huruf", "Bobot"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private int activeTasks;

    public TranscriptPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEADING));
        selectors.add(new JLabel("Mahasiswa:"));
        selectors.add(studentBox);
        selectors.add(new JLabel("Periode:"));
        selectors.add(periodBox);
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
        runAsync(() -> new Options(viewModel.findStudents(), viewModel.findAcademicPeriods()), options -> {
            studentBox.removeAllItems();
            for (Student student : options.students()) studentBox.addItem(new StudentOption(student));
            periodBox.removeAllItems();
            periodBox.addItem(new PeriodOption(null, "Semua Periode"));
            for (AcademicPeriod period : options.periods()) {
                periodBox.addItem(new PeriodOption(period.getId(), period.getAcademicYear() + " - " + period.getSemester()));
            }
        });
    }

    private void loadTranscript() {
        StudentOption student = (StudentOption) studentBox.getSelectedItem();
        PeriodOption period = (PeriodOption) periodBox.getSelectedItem();
        if (student == null || period == null) {
            showMessage("Pilih mahasiswa dan periode.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int studentId = student.student().getId();
        Integer periodId = period.id();
        runAsync(() -> viewModel.load(studentId, periodId), summary -> {
            tableModel.setRowCount(0);
            for (TranscriptEntry entry : summary.entries()) {
                double weight = Grade.fromCode(entry.grade()).orElseThrow().getWeight();
                tableModel.addRow(new Object[]{entry.courseCode(), entry.courseName(), entry.credits(),
                    entry.grade(), String.format("%.1f", weight)});
            }
            semesterIndexLabel.setText(periodId == null ? "IP Semester: -"
                    : String.format("IP Semester: %.2f", summary.semesterIndex()));
            cumulativeIndexLabel.setText(String.format("IPK: %.2f", summary.cumulativeIndex()));
            if (summary.entries().isEmpty()) showMessage("Belum ada mata kuliah bernilai pada pilihan ini.", JOptionPane.INFORMATION_MESSAGE);
        });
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
        studentBox.setEnabled(!busy);
        periodBox.setEnabled(!busy);
        loadButton.setEnabled(!busy);
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Transcript operation failed.", exception);
        showMessage(siakad.util.IndonesianUi.errorMessage(exception,
                "KHS tidak dapat dimuat."), JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "KHS / Transkrip", type);
    }

    private record Options(java.util.List<Student> students, java.util.List<AcademicPeriod> periods) { }

    private record StudentOption(Student student) {
        @Override public String toString() { return student.getNim() + " - " + student.getName(); }
    }

    private record PeriodOption(Integer id, String label) {
        @Override public String toString() { return label; }
    }
}
