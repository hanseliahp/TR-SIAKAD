package siakad.viewmodel;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import siakad.dao.LecturerDAO;
import siakad.dao.StudentDAO;
import siakad.dao.UserDAO;
import siakad.model.Lecturer;
import siakad.model.Student;
import siakad.model.User;
import siakad.util.PasswordHasher;

public class UserViewModel {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_USERNAME_LENGTH = 100;
    private final UserDAO userDAO = new UserDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    public List<User> findAll() throws SQLException { return userDAO.findAll(); }
    public List<Lecturer> findLecturers() throws SQLException { return lecturerDAO.findAll(); }
    public List<Student> findStudents() throws SQLException { return studentDAO.findAll(); }
    public int nextId() throws SQLException { return userDAO.nextId(); }

    public void insert(User user, char[] password) throws SQLException {
        try {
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
        if (userId <= 0) throw new IllegalArgumentException("Pilih akun yang valid untuk dihapus.");
        if (!userDAO.deleteForAdmin(userId, actingAdminId)) {
            throw new IllegalArgumentException("Akun tidak ditemukan.");
        }
    }

    private void validate(User user, char[] password, Integer excludedUserId) throws SQLException {
        if (user == null || user.getId() <= 0) throw new IllegalArgumentException("ID akun tidak valid.");
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        if (username.isEmpty() || username.length() > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi dan maksimal 100 karakter.");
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

    public Optional<User> authenticateAdmin(String username, char[] password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            if (password != null) Arrays.fill(password, '\0');
            throw new IllegalArgumentException("Masukkan nama pengguna dan kata sandi.");
        }
        try {
            Optional<User> match = userDAO.findByUsername(username.trim());
            if (match.isEmpty()) return Optional.empty();
            User user = match.get();
            if (!"ADMIN".equalsIgnoreCase(user.getRole())
                    || !PasswordHasher.verify(password, user.getPasswordHash())) {
                return Optional.empty();
            }
            if (PasswordHasher.isLegacySha256(user.getPasswordHash())) {
                String upgradedHash = PasswordHasher.hash(password);
                if (!userDAO.updatePasswordHash(user.getId(), user.getPasswordHash(), upgradedHash)) {
                    Optional<User> refreshed = userDAO.findByUsername(user.getUsername());
                    if (refreshed.isEmpty() || !"ADMIN".equalsIgnoreCase(refreshed.get().getRole())
                            || !PasswordHasher.verify(password, refreshed.get().getPasswordHash())) {
                        return Optional.empty();
                    }
                    return refreshed;
                }
                return Optional.of(new User(user.getId(), user.getUsername(), upgradedHash,
                        user.getRole(), user.getLecturerId(), user.getStudentId()));
            }
            return match;
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
