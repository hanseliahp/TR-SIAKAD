package siakad.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class AcademicMainFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(AcademicMainFrame.class.getName());
    private final Map<Component, Supplier<? extends JComponent>> pendingPanels = new HashMap<>();

    public AcademicMainFrame() {
        super("SIAKAD - Academic Information System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        JTabbedPane tabs = new JTabbedPane();
        addLazyTab(tabs, "Dashboard", DashboardPanel::new);
        addLazyTab(tabs, "Students", StudentView::new);
        addLazyTab(tabs, "Lecturers", LecturerPanel::new);
        addLazyTab(tabs, "Courses", CoursePanel::new);
        addLazyTab(tabs, "Class Schedule", ClassSchedulePanel::new);
        addLazyTab(tabs, "Enrollment", EnrollmentPanel::new);
        addLazyTab(tabs, "Master Data", MasterDataPanel::new);
        tabs.addChangeListener(event -> initializeSelectedPanel(tabs));
        add(tabs, BorderLayout.CENTER);
        initializeSelectedPanel(tabs);
    }

    private void addLazyTab(JTabbedPane tabs, String title, Supplier<? extends JComponent> factory) {
        JPanel placeholder = new JPanel(new BorderLayout());
        placeholder.add(new JLabel("Panel will load when selected.", SwingConstants.CENTER), BorderLayout.CENTER);
        tabs.addTab(title, placeholder);
        pendingPanels.put(placeholder, factory);
    }

    private void initializeSelectedPanel(JTabbedPane tabs) {
        Component placeholder = tabs.getSelectedComponent();
        Supplier<? extends JComponent> factory = pendingPanels.get(placeholder);
        if (factory == null) return;

        int index = tabs.getSelectedIndex();
        String title = tabs.getTitleAt(index);
        try {
            JComponent panel = factory.get();
            pendingPanels.remove(placeholder);
            tabs.setComponentAt(index, panel);
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Could not initialize the " + title + " panel.", exception);
            JOptionPane.showMessageDialog(this,
                    "Could not initialize the " + title + " panel: " + exception.getMessage()
                            + ". Select another tab and return to retry.",
                    "Panel initialization failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
