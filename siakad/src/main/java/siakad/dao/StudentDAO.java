package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Student;

public class StudentDAO {
    public boolean insert(Student student) throws SQLException {
        String sql = "INSERT INTO Mahasiswa (id_mahasiswa, nim, nama_mahasiswa, id_program_studi) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, student.getId());
            statement.setString(2, student.getNim());
            statement.setString(3, student.getName());
            setRequiredInt(statement, 4, student.getStudyProgramId());
            return statement.executeUpdate() == 1;
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Mahasiswa";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_mahasiswa, id_program_studi FROM Mahasiswa ORDER BY id_mahasiswa";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) students.add(map(result));
        }
        return students;
    }

    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_mahasiswa, id_program_studi FROM Mahasiswa WHERE id_mahasiswa = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Student> search(String keyword) throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_mahasiswa, id_program_studi FROM Mahasiswa "
                + "WHERE nim LIKE ? OR nama_mahasiswa LIKE ? ORDER BY id_mahasiswa";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) students.add(map(result));
            }
        }
        return students;
    }

    public List<Student> findByStudyProgramId(int studyProgramId) throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_mahasiswa, id_program_studi FROM Mahasiswa WHERE id_program_studi = ? ORDER BY id_mahasiswa";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studyProgramId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) students.add(map(result));
            }
        }
        return students;
    }

    public boolean update(Student student) throws SQLException {
        String sql = "UPDATE Mahasiswa SET nim = ?, nama_mahasiswa = ?, id_program_studi = ? WHERE id_mahasiswa = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getNim());
            statement.setString(2, student.getName());
            setRequiredInt(statement, 3, student.getStudyProgramId());
            statement.setInt(4, student.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Mahasiswa WHERE id_mahasiswa = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void setRequiredInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("A valid study program is required.");
        }
        statement.setInt(index, value);
    }

    private Student map(ResultSet result) throws SQLException {
        int studyProgramId = result.getInt("id_program_studi");
        Integer nullableStudyProgramId = result.wasNull() ? null : studyProgramId;
        return new Student(result.getInt("id_mahasiswa"), result.getString("nim"),
                result.getString("nama_mahasiswa"), nullableStudyProgramId);
    }
}
