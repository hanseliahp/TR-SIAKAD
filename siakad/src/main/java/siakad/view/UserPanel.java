package siakad.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import siakad.model.Lecturer;
import siakad.model.Student;
import siakad.model.User;
import siakad.viewmodel.UserViewModel;

public final class UserPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(UserPanel.class.getName());
    private final UserViewModel viewModel = new UserViewModel();
    private final int actingAdminId;
    private final JTextField idField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"ADMIN", "DOSEN", "MAHASISWA"});
    private final JComboBox<Lecturer> lecturerCombo = new JComboBox<>();
    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Pengguna", "Peran", "Dosen", "Mahasiswa"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton addButton = new JButton("Tambah Pengguna");
    private final JButton updateButton = new JButton("Ubah Pengguna");
    private final JButton deleteButton = new JButton("Hapus Pengguna");
    private final JButton clearButton = new JButton("Bersihkan Formulir");
    private final JButton refreshButton = new JButton("Muat Ulang");
    private List<User> users = List.of();
    private List<Lecturer> lecturers = List.of();
    private List<Student> students = List.of();
    private int activeTasks;

    public UserPanel(int actingAdminId) {
        this.actingAdminId = actingAdminId;
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        idField.setEditable(false);
        form.add(new javax.swing.JLabel("ID Pengguna (otomatis)"));
        form.add(idField);
        form.add(new javax.swing.JLabel("Nama Pengguna (wajib)"));
        form.add(usernameField);
        form.add(new javax.swing.JLabel("Kata Sandi (wajib saat tambah; kosong saat ubah berarti tidak diganti)"));
        form.add(passwordField);
        form.add(new javax.swing.JLabel("Peran"));
        form.add(roleCombo);
        form.add(new javax.swing.JLabel("Tautan Dosen"));
        form.add(lecturerCombo);
        form.add(new javax.swing.JLabel("Tautan Mahasiswa"));
        form.add(studentCombo);
        add(form, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) populateForm();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);
        actions.add(refreshButton);
        add(actions, BorderLayout.SOUTH);

        roleCombo.addActionListener(event -> updateRoleControls());
        addButton.addActionListener(event -> save(false));
        updateButton.addActionListener(event -> save(true));
        deleteButton.addActionListener(event -> deleteSelected());
        clearButton.addActionListener(event -> {
            clearForm();
            refreshData();
        });
        refreshButton.addActionListener(event -> refreshData());
        configureRenderers();
        updateRoleControls();
        updateSelectionButtons();
        refreshData();
    }

    private void configureRenderers() {
        lecturerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Lecturer lecturer
                        ? lecturer.getNip() + " - " + lecturer.getName() : "Pilih dosen");
                return this;
            }
        });
        studentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value instanceof Student student
                        ? student.getNim() + " - " + student.getName() : "Pilih mahasiswa");
                return this;
            }
        });
    }

    private void refreshData() {
        runAsync(() -> new PanelData(viewModel.findAll(), viewModel.findLecturers(),
                viewModel.findStudents(), viewModel.nextId()), data -> {
            users = data.users();
            lecturers = data.lecturers();
            students = data.students();
            lecturerCombo.setModel(comboModel(lecturers));
            studentCombo.setModel(comboModel(students));
            showRows();
            if (table.getSelectedRow() < 0) idField.setText(String.valueOf(data.nextId()));
        });
    }

    private static <T> DefaultComboBoxModel<T> comboModel(List<T> values) {
        DefaultComboBoxModel<T> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        values.forEach(model::addElement);
        return model;
    }

    private void showRows() {
        tableModel.setRowCount(0);
        for (User user : users) {
            tableModel.addRow(new Object[]{user.getId(), user.getUsername(), user.getRole(),
                lecturerLabel(user.getLecturerId()), studentLabel(user.getStudentId())});
        }
    }

    private String lecturerLabel(Integer id) {
        if (id == null) return "-";
        return lecturers.stream().filter(value -> value.getId() == id)
                .map(value -> value.getNip() + " - " + value.getName()).findFirst().orElse("Data dosen tidak ditemukan");
    }

    private String studentLabel(Integer id) {
        if (id == null) return "-";
        return students.stream().filter(value -> value.getId() == id)
                .map(value -> value.getNim() + " - " + value.getName()).findFirst().orElse("Data mahasiswa tidak ditemukan");
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        boolean selected = row >= 0;
        updateSelectionButtons();
        if (!selected) return;
        int modelRow = table.convertRowIndexToModel(row);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        User user = users.stream().filter(value -> value.getId() == id).findFirst().orElse(null);
        if (user == null) return;
        idField.setText(String.valueOf(user.getId()));
        usernameField.setText(user.getUsername());
        passwordField.setText("");
        roleCombo.setSelectedItem(user.getRole());
        lecturerCombo.setSelectedItem(findLecturer(user.getLecturerId()));
        studentCombo.setSelectedItem(findStudent(user.getStudentId()));
        updateRoleControls();
    }

    private Lecturer findLecturer(Integer id) {
        if (id == null) return null;
        return lecturers.stream().filter(value -> value.getId() == id).findFirst().orElse(null);
    }

    private Student findStudent(Integer id) {
        if (id == null) return null;
        return students.stream().filter(value -> value.getId() == id).findFirst().orElse(null);
    }

    private void updateRoleControls() {
        String role = (String) roleCombo.getSelectedItem();
        lecturerCombo.setEnabled("DOSEN".equals(role));
        studentCombo.setEnabled("MAHASISWA".equals(role));
        if (!"DOSEN".equals(role)) lecturerCombo.setSelectedItem(null);
        if (!"MAHASISWA".equals(role)) studentCombo.setSelectedItem(null);
    }

    private void save(boolean update) {
        final int id;
        try {
            id = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException exception) {
            showError(new IllegalArgumentException("ID pengguna belum tersedia. Muat ulang data, lalu coba lagi."));
            return;
        }
        if (update && table.getSelectedRow() < 0) {
            showError(new IllegalArgumentException("Pilih akun yang akan diubah."));
            return;
        }
        String role = (String) roleCombo.getSelectedItem();
        Lecturer lecturer = "DOSEN".equals(role) ? (Lecturer) lecturerCombo.getSelectedItem() : null;
        Student student = "MAHASISWA".equals(role) ? (Student) studentCombo.getSelectedItem() : null;
        User draft = new User(id, usernameField.getText(), null, role,
                lecturer == null ? null : lecturer.getId(), student == null ? null : student.getId());
        char[] password = passwordField.getPassword();
        passwordField.setText("");
        runAsync(() -> {
            if (update) viewModel.update(draft, password);
            else viewModel.insert(draft, password);
            return true;
        }, ignored -> {
            JOptionPane.showMessageDialog(this,
                    update ? "Data akun berhasil diubah." : "Akun berhasil ditambahkan.",
                    "SIAKAD", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        });
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError(new IllegalArgumentException("Pilih akun yang akan dihapus."));
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        String username = String.valueOf(tableModel.getValueAt(modelRow, 1));
        int choice = JOptionPane.showConfirmDialog(this,
                "Hapus akun " + username + "?", "Konfirmasi Penghapusan", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        runAsync(() -> {
            viewModel.delete(id, actingAdminId);
            return true;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "Akun berhasil dihapus.", "SIAKAD", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        });
    }

    private void clearForm() {
        table.clearSelection();
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedItem("ADMIN");
        lecturerCombo.setSelectedItem(null);
        studentCombo.setSelectedItem(null);
        idField.setText("");
        updateRoleControls();
        updateSelectionButtons();
    }

    private void updateSelectionButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        updateButton.setEnabled(selected && activeTasks == 0);
        deleteButton.setEnabled(selected && activeTasks == 0);
        addButton.setEnabled(activeTasks == 0);
        clearButton.setEnabled(activeTasks == 0);
        refreshButton.setEnabled(activeTasks == 0);
    }

    private <T> void runAsync(java.util.concurrent.Callable<T> operation,
            java.util.function.Consumer<T> onSuccess) {
        activeTasks++;
        setBusy(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return operation.call(); }

            @Override protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError(exception);
                } catch (ExecutionException exception) {
                    showError(exception.getCause());
                } finally {
                    activeTasks--;
                    setBusy(activeTasks > 0);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        idField.setEnabled(!busy);
        usernameField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        roleCombo.setEnabled(!busy);
        lecturerCombo.setEnabled(!busy && "DOSEN".equals(roleCombo.getSelectedItem()));
        studentCombo.setEnabled(!busy && "MAHASISWA".equals(roleCombo.getSelectedItem()));
        table.setEnabled(!busy);
        updateSelectionButtons();
    }

    private void showError(Throwable exception) {
        Throwable cause = exception;
        while (cause instanceof ExecutionException && cause.getCause() != null) cause = cause.getCause();
        if (cause instanceof SQLException) {
            LOGGER.log(Level.SEVERE, "Operasi manajemen pengguna gagal.", cause);
        } else {
            LOGGER.log(Level.WARNING, "Operasi manajemen pengguna gagal.", cause);
        }
        String message = cause instanceof SQLException
                ? "Operasi basis data gagal. Periksa koneksi, username, dan tautan data." : cause.getMessage();
        JOptionPane.showMessageDialog(this,
                message == null || message.isBlank() ? "Operasi tidak dapat diselesaikan." : message,
                "Operasi Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private record PanelData(List<User> users, List<Lecturer> lecturers, List<Student> students, int nextId) { }
}
