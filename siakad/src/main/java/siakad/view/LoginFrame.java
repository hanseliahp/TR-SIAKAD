package siakad.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import siakad.model.User;
import siakad.viewmodel.UserViewModel;

public final class LoginFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(LoginFrame.class.getName());

    private final UserViewModel viewModel = new UserViewModel();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("Sign in");
    private final JButton exitButton = new JButton("Exit");

    public LoginFrame() {
        setTitle("SIAKAD - Admin Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 12, 20));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.add(loginButton);
        actions.add(exitButton);
        add(actions, BorderLayout.SOUTH);

        loginButton.addActionListener(event -> signIn());
        passwordField.addActionListener(event -> signIn());
        exitButton.addActionListener(event -> dispose());
        siakad.util.IndonesianUi.localize(this);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void signIn() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        passwordField.setText("");
        if (username.isEmpty() || password.length == 0) {
            java.util.Arrays.fill(password, '\0');
            JOptionPane.showMessageDialog(this, "Masukkan nama pengguna dan kata sandi.",
                    "Data Masuk Belum Lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        new SwingWorker<Optional<User>, Void>() {
            @Override
            protected Optional<User> doInBackground() throws SQLException {
                return viewModel.authenticateAdmin(username, password);
            }

            @Override
            protected void done() {
                try {
                    Optional<User> authenticated = get();
                    if (authenticated.isEmpty()) {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Nama pengguna atau kata sandi salah, atau akun ini bukan Administrator.",
                                "Gagal Masuk", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    dispose();
                    new AcademicMainFrame(authenticated.get(), () -> new LoginFrame().setVisible(true))
                            .setVisible(true);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showDatabaseError(exception);
                } catch (ExecutionException exception) {
                    showDatabaseError(exception.getCause());
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        usernameField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        loginButton.setEnabled(!busy);
        exitButton.setEnabled(!busy);
    }

    private void showDatabaseError(Throwable exception) {
        LOGGER.log(Level.SEVERE, "Admin sign-in failed.", exception);
        JOptionPane.showMessageDialog(this,
                "Layanan masuk tidak tersedia. Periksa pengaturan koneksi basis data, lalu coba lagi.",
                "Kesalahan Masuk", JOptionPane.ERROR_MESSAGE);
    }
}
