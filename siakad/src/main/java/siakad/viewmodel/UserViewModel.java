package siakad.viewmodel;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import siakad.dao.LecturerDAO;
import siakad.dao.StudentDAO;
import siakad.dao.UserDAO;
import siakad.model.Lecturer;
import siakad.model.Role;
import siakad.model.Student;
import siakad.model.User;
import siakad.model.UserSession;
import siakad.security.AuthenticationDataAccess;
import siakad.security.SessionContext;
import siakad.util.PasswordHasher;

public class UserViewModel {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_USERNAME_LENGTH = 50;
    private final UserDAO userDAO = new UserDAO();
    private final AuthenticationDataAccess authenticationDataAccess = new AuthenticationDataAccess();
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    public List<User> findAll() throws SQLException { SessionContext.requireAdmin(); return userDAO.findAll(); }
    public List<Lecturer> findLecturers() throws SQLException { SessionContext.requireAdmin(); return lecturerDAO.findAll(); }
    public List<Student> findStudents() throws SQLException { SessionContext.requireAdmin(); return studentDAO.findAll(); }
    public int nextId() throws SQLException { SessionContext.requireAdmin(); return userDAO.nextId(); }

    public void insert(User user, char[] password) throws SQLException {
        try {
            SessionContext.requireAdmin();
            validate(user, password, null);
            String hash = PasswordHasher.hash(password);
            User stored = new User(user.getId(), user.getUsername().trim(), hash, user.getRole(),
                    user.getLecturerId(), user.getStudentId());
            if (!userDAO.insert(stored)) throw new IllegalStateException("Akun tidak berhasil ditambahkan.");
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    public void update(User user, char[] password) throws SQLException {
        try {
            SessionContext.requireAdmin();
            boolean replacePassword = password != null && password.length > 0;
            validate(user, replacePassword ? password : null, user.getId());
            String hash = replacePassword ? PasswordHasher.hash(password) : null;
            User updated = new User(user.getId(), user.getUsername().trim(), null, user.getRole(),
                    user.getLecturerId(), user.getStudentId());
            if (!userDAO.update(updated, hash)) throw new IllegalStateException("Akun tidak ditemukan atau tidak berubah.");
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    public void delete(int userId, int actingAdminId) throws SQLException {
        SessionContext.requireAdmin();
        int authenticatedAdminId = SessionContext.requireSession().getUser().getId();
        if (actingAdminId != authenticatedAdminId) throw new SecurityException("Identitas Admin tidak sesuai sesi.");
        if (userId <= 0) throw new IllegalArgumentException("Pilih akun yang valid untuk dihapus.");
        if (!userDAO.deleteForAdmin(userId, authenticatedAdminId)) {
            throw new IllegalArgumentException("Akun tidak ditemukan.");
        }
    }

    private void validate(User user, char[] password, Integer excludedUserId) throws SQLException {
        if (user == null || user.getId() <= 0) throw new IllegalArgumentException("ID akun tidak valid.");
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        if (username.isEmpty() || username.length() > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi dan maksimal 50 karakter.");
        }
        if (userDAO.existsByUsername(username, excludedUserId)) {
            throw new IllegalArgumentException("Nama pengguna sudah digunakan.");
        }
        if (password != null && password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Kata sandi harus terdiri dari minimal 6 karakter.");
        }

        String role = user.getRole();
        if (!"ADMIN".equals(role) && !"DOSEN".equals(role) && !"MAHASISWA".equals(role)) {
            throw new IllegalArgumentException("Pilih peran akun yang valid.");
        }
        Integer lecturerId = user.getLecturerId();
        Integer studentId = user.getStudentId();
        if ("ADMIN".equals(role)) {
            if (lecturerId != null || studentId != null) {
                throw new IllegalArgumentException("Akun Administrator tidak boleh ditautkan ke dosen atau mahasiswa.");
            }
            return;
        }
        if ("DOSEN".equals(role)) {
            if (lecturerId == null || studentId != null || lecturerDAO.findById(lecturerId).isEmpty()) {
                throw new IllegalArgumentException("Pilih data dosen yang tersedia untuk akun DOSEN.");
            }
            if (userDAO.existsByLinkedPerson(role, lecturerId, excludedUserId)) {
                throw new IllegalArgumentException("Dosen tersebut sudah memiliki akun.");
            }
            return;
        }
        if (studentId == null || lecturerId != null || studentDAO.findById(studentId).isEmpty()) {
            throw new IllegalArgumentException("Pilih data mahasiswa yang tersedia untuk akun MAHASISWA.");
        }
        if (userDAO.existsByLinkedPerson(role, studentId, excludedUserId)) {
            throw new IllegalArgumentException("Mahasiswa tersebut sudah memiliki akun.");
        }
    }

    public Optional<UserSession> authenticate(String username, char[] password) throws SQLException {
        try {
            String normalizedUsername = username == null ? "" : username.trim();
            if (normalizedUsername.isEmpty() || password == null || password.length == 0) {
                throw new IllegalArgumentException("Masukkan nama pengguna dan kata sandi.");
            }
            if (normalizedUsername.length() > MAX_USERNAME_LENGTH) {
                throw new IllegalArgumentException("Nama pengguna maksimal 50 karakter.");
            }

            return authenticationDataAccess.authenticate(normalizedUsername, password);
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    public Optional<User> authenticateAdmin(String username, char[] password) throws SQLException {
        return authenticate(username, password)
                .filter(session -> session.getRole() == Role.ADMIN)
                .map(UserSession::getUser);
    }

}
