package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Lecturer;

public class LecturerDAO extends SessionBoundDAO {
    public boolean insert(Lecturer lecturer) throws SQLException {
        String sql = "INSERT INTO dosen (id_dosen, nip, nama_dosen) VALUES (?, ?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lecturer.getId());
            statement.setString(2, lecturer.getNip());
            statement.setString(3, lecturer.getName());
            return statement.executeUpdate() == 1;
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dosen";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public List<Lecturer> findAll() throws SQLException {
        String sql = "SELECT id_dosen, nip, nama_dosen FROM dosen ORDER BY id_dosen";
        List<Lecturer> lecturers = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) lecturers.add(map(result));
        }
        return lecturers;
    }

    public Optional<Lecturer> findById(int id) throws SQLException {
        String sql = "SELECT id_dosen, nip, nama_dosen FROM dosen WHERE id_dosen = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Optional<Lecturer> findOwnProfile() throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT id_dosen, nip, nama_dosen FROM dosen WHERE id_dosen = ?";
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Optional<Lecturer> findByIdForAuthentication(int id) throws SQLException {
        String sql = "SELECT id_dosen, nip, nama_dosen FROM dosen WHERE id_dosen = ?";
        try (Connection connection = openAuthenticationConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Lecturer> search(String keyword) throws SQLException {
        String sql = "SELECT id_dosen, nip, nama_dosen FROM dosen WHERE nip LIKE ? OR nama_dosen LIKE ? ORDER BY id_dosen";
        List<Lecturer> lecturers = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) lecturers.add(map(result));
            }
        }
        return lecturers;
    }

    public boolean update(Lecturer lecturer) throws SQLException {
        String sql = "UPDATE dosen SET nip = ?, nama_dosen = ? WHERE id_dosen = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, lecturer.getNip());
            statement.setString(2, lecturer.getName());
            statement.setInt(3, lecturer.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM dosen WHERE id_dosen = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Lecturer map(ResultSet result) throws SQLException {
        return new Lecturer(result.getInt("id_dosen"), result.getString("nip"), result.getString("nama_dosen"));
    }
}
