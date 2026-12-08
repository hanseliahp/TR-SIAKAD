package siakad.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import siakad.model.AcademicPeriod;
import siakad.viewmodel.AcademicMasterViewModel;

public class DashboardPanel extends JPanel {
    private final AcademicMasterViewModel viewModel = new AcademicMasterViewModel();
    private final JPanel countsPanel = new JPanel(new GridLayout(0, 2, 12, 12));
    private final JTextArea periodsArea = new JTextArea(8, 40);
    private final JButton refreshButton = new JButton("Refresh dashboard");

    public DashboardPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        periodsArea.setEditable(false);
        refreshButton.addActionListener(event -> refreshData());
        add(refreshButton, BorderLayout.NORTH);
        add(countsPanel, BorderLayout.CENTER);
        JPanel periodsPanel = new JPanel(new BorderLayout(6, 6));
        periodsPanel.add(new JLabel("Academic periods"), BorderLayout.NORTH);
        periodsPanel.add(new JScrollPane(periodsArea), BorderLayout.CENTER);
        add(periodsPanel, BorderLayout.SOUTH);
        refreshData();
    }

    private void refreshData() {
        refreshButton.setEnabled(false);
        new SwingWorker<DashboardData, Void>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                return new DashboardData(viewModel.getDashboardCounts(), viewModel.findAcademicPeriods());
            }

            @Override
            protected void done() {
                try {
                    showData(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                } finally {
                    refreshButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void showData(DashboardData data) {
        countsPanel.removeAll();
        data.counts().forEach((label, count) -> {
            countsPanel.add(new JLabel(label));
            countsPanel.add(new JLabel(String.valueOf(count)));
        });
        StringBuilder periods = new StringBuilder();
        for (AcademicPeriod period : data.periods()) {
            periods.append(period.getId()).append("  ")
                    .append(period.getAcademicYear()).append(" / ")
                    .append(period.getSemester()).append(System.lineSeparator());
        }
        periodsArea.setText(periods.isEmpty() ? "No academic periods found." : periods.toString());
        revalidate();
        repaint();
    }

    private void showError(Throwable exception) {
        String message = exception.getMessage();
        JOptionPane.showMessageDialog(this, message == null ? exception.toString() : message,
                "Dashboard load failed", JOptionPane.ERROR_MESSAGE);
    }

    private record DashboardData(Map<String, Integer> counts, List<AcademicPeriod> periods) { }
}
