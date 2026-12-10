package siakad.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
import siakad.model.Grade;
import siakad.model.TranscriptEntry;
import siakad.model.TranscriptSummary;
import siakad.viewmodel.TranscriptViewModel;

public final class StudentTranscriptPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentTranscriptPanel.class.getName());

    private final TranscriptViewModel viewModel = new TranscriptViewModel();
    private final JLabel statusLabel = new JLabel("Memuat KHS...");
    private final JLabel cumulativeIndexLabel = new JLabel("IPK: -");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tahun Ajar", "Semester", "Kode MK", "Mata Kuliah", "SKS", "Nilai Huruf", "Nilai Angka", "IPS"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentTranscriptPanel() {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel summary = new JPanel(new java.awt.BorderLayout());
        summary.add(statusLabel, java.awt.BorderLayout.WEST);
        summary.add(cumulativeIndexLabel, java.awt.BorderLayout.EAST);
        add(summary, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        loadTranscript();
    }

    private void loadTranscript() {
        new SwingWorker<TranscriptSummary, Void>() {
            @Override
            protected TranscriptSummary doInBackground() throws Exception {
                return viewModel.loadOwn(null);
            }

            @Override
            protected void done() {
                try {
                    showTranscript(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private void showTranscript(TranscriptSummary summary) {
        tableModel.setRowCount(0);
        Map<Integer, List<TranscriptEntry>> entriesByPeriod = new LinkedHashMap<>();
        for (TranscriptEntry entry : summary.entries()) {
            entriesByPeriod.computeIfAbsent(entry.academicPeriodId(), key -> new ArrayList<>()).add(entry);
        }
        for (List<TranscriptEntry> periodEntries : entriesByPeriod.values()) {
            double semesterIndex = TranscriptViewModel.calculateIndex(periodEntries);
            for (TranscriptEntry entry : periodEntries) {
                double points = Grade.fromCode(entry.grade()).orElseThrow(
                        () -> new IllegalArgumentException("Terdapat nilai huruf yang tidak valid.")).getWeight();
                tableModel.addRow(new Object[]{entry.academicYear(), entry.semester(), entry.courseCode(),
                    entry.courseName(), entry.credits(), entry.grade(), String.format(Locale.ROOT, "%.1f", points),
                    String.format(Locale.ROOT, "%.2f", semesterIndex)});
            }
        }
        cumulativeIndexLabel.setText("IPK: " + String.format(Locale.ROOT, "%.2f", summary.cumulativeIndex()));
        statusLabel.setText(summary.entries().isEmpty()
                ? "Belum ada mata kuliah dengan nilai akhir."
                : "IPS dihitung per semester dengan bobot nilai dan SKS yang digunakan aplikasi.");
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student transcript could not be loaded.", exception);
        statusLabel.setText("KHS tidak dapat dimuat.");
        cumulativeIndexLabel.setText("IPK: tidak tersedia");
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "KHS mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
