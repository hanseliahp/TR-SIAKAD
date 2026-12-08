package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.User;

public class UserDAO {
    private static final String COLUMNS = "id_user, username, password_hash, `role`, id_dosen, id_mahasiswa";

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM `user` WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public boolean updatePasswordHash(int userId, String expectedHash, String newHash) throws SQLException {
        String sql = "UPDATE `user` SET password_hash = ? WHERE id_user = ? AND password_hash = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newHash);
            statement.setInt(2, userId);
            statement.setString(3, expectedHash);
            return statement.executeUpdate() == 1;
        }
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
