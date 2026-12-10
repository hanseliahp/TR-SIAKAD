package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.User;
import siakad.security.SessionContext;

public class UserDAO extends SessionBoundDAO {
    private static final String COLUMNS = "id_user, username, password_hash, `role`, id_dosen, id_mahasiswa";

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM `user` ORDER BY id_user";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) users.add(map(result));
        }
        return users;
    }

    public Optional<User> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM `user` WHERE id_user = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM `user` WHERE username = ?";
        try (Connection connection = openAuthenticationConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public int nextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_user), 0) + 1 FROM `user`";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public boolean existsByUsername(String username) throws SQLException {
        return existsByUsername(username, null);
    }

    public boolean existsByUsername(String username, Integer excludedUserId) throws SQLException {
        String sql = "SELECT 1 FROM `user` WHERE username = ?"
                + (excludedUserId == null ? "" : " AND id_user <> ?") + " LIMIT 1";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            if (excludedUserId != null) statement.setInt(2, excludedUserId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean existsByLinkedPerson(String role, int personId, Integer excludedUserId) throws SQLException {
        String linkColumn = switch (role) {
            case "DOSEN" -> "id_dosen";
            case "MAHASISWA" -> "id_mahasiswa";
            default -> throw new IllegalArgumentException("Peran akun tidak valid.");
        };
        String sql = "SELECT 1 FROM `user` WHERE `role` = ? AND " + linkColumn + " = ?"
                + (excludedUserId == null ? "" : " AND id_user <> ?") + " LIMIT 1";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role);
            statement.setInt(2, personId);
            if (excludedUserId != null) statement.setInt(3, excludedUserId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean insert(User user) throws SQLException {
        String sql = "INSERT INTO `user` (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, user);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean update(User user, String newPasswordHash) throws SQLException {
        boolean replacePassword = newPasswordHash != null && !newPasswordHash.isBlank();
        String sql = "UPDATE `user` SET username = ?, `role` = ?, id_dosen = ?, id_mahasiswa = ?"
                + (replacePassword ? ", password_hash = ?" : "") + " WHERE id_user = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getRole());
            setNullableInt(statement, 3, user.getLecturerId());
            setNullableInt(statement, 4, user.getStudentId());
            int parameter = 5;
            if (replacePassword) statement.setString(parameter++, newPasswordHash);
            statement.setInt(parameter, user.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        SessionContext.requireAdmin();
        int actorId = SessionContext.requireSession().getUser().getId();
        return deleteForAdmin(id, actorId);
    }

    private boolean deleteUnsafe(int id) throws SQLException {
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM `user` WHERE id_user = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteForAdmin(int id, int actingAdminId) throws SQLException {
        SessionContext.requireAdmin();
        int authenticatedAdminId = SessionContext.requireSession().getUser().getId();
        if (actingAdminId != authenticatedAdminId) throw new SecurityException("Identitas Admin tidak sesuai sesi.");
        try (Connection connection = openAdminConnection()) {
            connection.setAutoCommit(false);
            try {
                List<Integer> adminIds = new ArrayList<>();
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT id_user FROM `user` WHERE `role` = 'ADMIN' ORDER BY id_user FOR UPDATE");
                     ResultSet result = statement.executeQuery()) {
                    while (result.next()) adminIds.add(result.getInt(1));
                }
                if (id == authenticatedAdminId) throw new IllegalArgumentException("Akun yang sedang digunakan tidak dapat dihapus.");

                String role = null;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT `role` FROM `user` WHERE id_user = ? FOR UPDATE")) {
                    statement.setInt(1, id);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) role = result.getString(1);
                    }
                }
                if (role == null) {
                    connection.commit();
                    return false;
                }
                if ("ADMIN".equalsIgnoreCase(role) && adminIds.size() <= 1) {
                    throw new IllegalArgumentException("Akun Administrator terakhir tidak dapat dihapus.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM `user` WHERE id_user = ?")) {
                    statement.setInt(1, id);
                    boolean deleted = statement.executeUpdate() == 1;
                    connection.commit();
                    return deleted;
                }
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    public boolean updatePasswordHash(int userId, String expectedHash, String newHash) throws SQLException {
        String sql = "UPDATE `user` SET password_hash = ? WHERE id_user = ? AND password_hash = ?";
        try (Connection connection = openAuthenticationConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newHash);
            statement.setInt(2, userId);
            statement.setString(3, expectedHash);
            return statement.executeUpdate() == 1;
        }
    }

    private static void bind(PreparedStatement statement, User user) throws SQLException {
        statement.setInt(1, user.getId());
        statement.setString(2, user.getUsername());
        statement.setString(3, user.getPasswordHash());
        statement.setString(4, user.getRole());
        setNullableInt(statement, 5, user.getLecturerId());
        setNullableInt(statement, 6, user.getStudentId());
    }

    private static void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) statement.setNull(index, java.sql.Types.INTEGER);
        else statement.setInt(index, value);
    }

    private static User map(ResultSet result) throws SQLException {
        int lecturerId = result.getInt("id_dosen");
        Integer nullableLecturerId = result.wasNull() ? null : lecturerId;
        int studentId = result.getInt("id_mahasiswa");
        Integer nullableStudentId = result.wasNull() ? null : studentId;
        return new User(result.getInt("id_user"), result.getString("username"),
                result.getString("password_hash"), result.getString("role"), nullableLecturerId, nullableStudentId);
    }
}
