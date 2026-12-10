package siakad.view;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
import siakad.model.EnrollmentRow;
import siakad.viewmodel.EnrollmentViewModel;

public final class StudentKstPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentKstPanel.class.getName());

    private final EnrollmentViewModel viewModel = new EnrollmentViewModel();
    private final JLabel statusLabel = new JLabel("Memuat KST...");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Kode Mata Kuliah", "Mata Kuliah", "SKS", "ID Kelas", "Dosen"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentKstPanel() {
        setLayout(new java.awt.BorderLayout(8, 8));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, java.awt.BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);
        loadKst();
    }

    private void loadKst() {
        new SwingWorker<List<EnrollmentRow>, Void>() {
            @Override
            protected List<EnrollmentRow> doInBackground() throws Exception {
                return viewModel.findOwnDetailed();
            }

            @Override
            protected void done() {
                try {
                    List<EnrollmentRow> rows = get();
                    tableModel.setRowCount(0);
                    Set<Integer> registrations = new HashSet<>();
                    for (EnrollmentRow row : rows) {
                        if (!registrations.add(row.registrationId())) continue;
                        tableModel.addRow(new Object[]{row.courseCode(), row.courseName(), row.credits(),
                            row.courseClassId(), valueOrUnavailable(row.lecturerName())});
                    }
                    statusLabel.setText(rows.isEmpty() ? "Belum ada data KST." : "KST (hanya baca).");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                }
            }
        }.execute();
    }

    private static String valueOrUnavailable(String value) {
        return value == null || value.isBlank() ? "Tidak tersedia" : value;
    }

    private void showError(Throwable exception) {
        LOGGER.log(exception instanceof SQLException ? Level.SEVERE : Level.WARNING,
                "Student KST could not be loaded.", exception);
        statusLabel.setText("KST tidak dapat dimuat.");
        JOptionPane.showMessageDialog(this,
                siakad.util.IndonesianUi.errorMessage(exception, "KST mahasiswa tidak dapat dimuat."),
                "SIAKAD", JOptionPane.ERROR_MESSAGE);
    }
}
