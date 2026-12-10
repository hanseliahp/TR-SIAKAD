package siakad.security;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import siakad.dao.LecturerDAO;
import siakad.dao.StudentDAO;
import siakad.dao.UserDAO;
import siakad.model.Lecturer;
import siakad.model.Role;
import siakad.model.Student;
import siakad.model.User;
import siakad.model.UserSession;
import siakad.util.PasswordHasher;

public final class AuthenticationDataAccess {
    private static final int MAX_USERNAME_LENGTH = 50;
    private final UserDAO userDAO = new UserDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    public Optional<UserSession> authenticate(String username, char[] password) throws SQLException {
        try {
            String normalizedUsername = username == null ? "" : username.trim();
            if (normalizedUsername.isEmpty() || password == null || password.length == 0) {
                throw new IllegalArgumentException("Masukkan nama pengguna dan kata sandi.");
            }
            if (normalizedUsername.length() > MAX_USERNAME_LENGTH) {
                throw new IllegalArgumentException("Nama pengguna maksimal 50 karakter.");
            }

            try (SessionContext.AuthenticationAccess ignored = SessionContext.beginAuthentication()) {
                Optional<User> match = userDAO.findByUsername(normalizedUsername);
                if (match.isEmpty() || !PasswordHasher.verify(password, match.get().getPasswordHash())) {
                    return Optional.empty();
                }

                User user = match.get();
                Role role = roleFor(user);
                String displayName = resolveDisplayName(user, role);
                if (PasswordHasher.isLegacySha256(user.getPasswordHash())) {
                    String upgradedHash = PasswordHasher.hash(password);
                    userDAO.updatePasswordHash(user.getId(), user.getPasswordHash(), upgradedHash);
                    Optional<User> refreshed = userDAO.findByUsername(normalizedUsername);
                    if (refreshed.isEmpty() || !PasswordHasher.verify(password, refreshed.get().getPasswordHash())) {
                        return Optional.empty();
                    }
                    user = refreshed.get();
                    role = roleFor(user);
                    displayName = resolveDisplayName(user, role);
                }

                UserSession session = new UserSession(user, role, displayName, LocalDateTime.now());
                SessionContext.registerAuthenticatedSession(session);
                return Optional.of(session);
            }
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    private Role roleFor(User user) {
        try {
            return Role.fromDatabase(user.getRole());
        } catch (IllegalArgumentException exception) {
            throw new InvalidAccountException("Peran akun tidak valid. Hubungi administrator.", exception);
        }
    }

    private String resolveDisplayName(User user, Role role) throws SQLException {
        Integer lecturerId = user.getLecturerId();
        Integer studentId = user.getStudentId();
        return switch (role) {
            case ADMIN -> {
                if (lecturerId != null || studentId != null) throw invalidProfile();
                yield user.getUsername();
            }
            case DOSEN -> {
                if (lecturerId == null || lecturerId <= 0 || studentId != null) throw invalidProfile();
                Lecturer lecturer = lecturerDAO.findByIdForAuthentication(lecturerId).orElseThrow(this::invalidProfile);
                yield requireProfileName(lecturer.getName());
            }
            case MAHASISWA -> {
                if (studentId == null || lecturerId != null || studentId <= 0) throw invalidProfile();
                Student student = studentDAO.findByIdForAuthentication(studentId).orElseThrow(this::invalidProfile);
                yield requireProfileName(student.getName());
            }
        };
    }

    private static String requireProfileName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidAccountException("Nama profil akun tidak valid. Hubungi administrator.");
        }
        return name.trim();
    }

    private InvalidAccountException invalidProfile() {
        return new InvalidAccountException("Relasi profil akun tidak valid atau profil tidak tersedia. Hubungi administrator.");
    }
}
