package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Faculty;

public class FacultyDAO {
    public boolean insert(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO fakultas (id_fakultas, kode_fakultas, nama_fakultas) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, faculty.getId());
            statement.setString(2, faculty.getFacultyCode());
            statement.setString(3, faculty.getName());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Faculty> findAll() throws SQLException {
        String sql = "SELECT id_fakultas, kode_fakultas, nama_fakultas FROM fakultas ORDER BY id_fakultas";
        List<Faculty> faculties = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) faculties.add(map(result));
        }
        return faculties;
    }

    public Optional<Faculty> findById(int id) throws SQLException {
        String sql = "SELECT id_fakultas, kode_fakultas, nama_fakultas FROM fakultas WHERE id_fakultas = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Faculty> search(String keyword) throws SQLException {
        String sql = "SELECT id_fakultas, kode_fakultas, nama_fakultas FROM fakultas "
                + "WHERE kode_fakultas LIKE ? OR nama_fakultas LIKE ? ORDER BY id_fakultas";
        List<Faculty> faculties = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) faculties.add(map(result));
            }
        }
        return faculties;
    }

    public boolean update(Faculty faculty) throws SQLException {
        String sql = "UPDATE fakultas SET kode_fakultas = ?, nama_fakultas = ? WHERE id_fakultas = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, faculty.getFacultyCode());
            statement.setString(2, faculty.getName());
            statement.setInt(3, faculty.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM fakultas WHERE id_fakultas = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Faculty map(ResultSet result) throws SQLException {
        return new Faculty(result.getInt("id_fakultas"), result.getString("kode_fakultas"),
                result.getString("nama_fakultas"));
    }
}
