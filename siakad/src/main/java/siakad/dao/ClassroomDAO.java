package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Classroom;

public class ClassroomDAO {
    public boolean insert(Classroom classroom) throws SQLException {
        String sql = "INSERT INTO ruang_kelas (id_ruang_kelas, kode_ruang_kelas, gedung) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classroom.getId());
            statement.setString(2, classroom.getCode());
            statement.setString(3, classroom.getBuilding());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Classroom> findAll() throws SQLException {
        String sql = "SELECT id_ruang_kelas, kode_ruang_kelas, gedung FROM ruang_kelas ORDER BY id_ruang_kelas";
        List<Classroom> classrooms = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) classrooms.add(map(result));
        }
        return classrooms;
    }

    public Optional<Classroom> findById(int id) throws SQLException {
        String sql = "SELECT id_ruang_kelas, kode_ruang_kelas, gedung FROM ruang_kelas WHERE id_ruang_kelas = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Classroom> search(String keyword) throws SQLException {
        String sql = "SELECT id_ruang_kelas, kode_ruang_kelas, gedung FROM ruang_kelas WHERE kode_ruang_kelas LIKE ? OR gedung LIKE ? ORDER BY id_ruang_kelas";
        List<Classroom> classrooms = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) classrooms.add(map(result));
            }
        }
        return classrooms;
    }

    public boolean update(Classroom classroom) throws SQLException {
        String sql = "UPDATE ruang_kelas SET kode_ruang_kelas = ?, gedung = ? WHERE id_ruang_kelas = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classroom.getCode());
            statement.setString(2, classroom.getBuilding());
            statement.setInt(3, classroom.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM ruang_kelas WHERE id_ruang_kelas = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Classroom map(ResultSet result) throws SQLException {
        return new Classroom(result.getInt("id_ruang_kelas"), result.getString("kode_ruang_kelas"), result.getString("gedung"));
    }
}
