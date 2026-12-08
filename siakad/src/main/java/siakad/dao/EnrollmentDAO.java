package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Enrollment;

public class EnrollmentDAO {
    private static final String COLUMNS = "id_registrasi, id_mahasiswa, id_kelas_mata_kuliah, nilai";

    public boolean insert(Enrollment enrollment) throws SQLException {
        String sql = "INSERT INTO Registrasi (" + COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollment.getId());
            setNullableInt(statement, 2, enrollment.getStudentId());
            setNullableInt(statement, 3, enrollment.getCourseClassId());
            statement.setString(4, enrollment.getGrade());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Enrollment> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Registrasi ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) enrollments.add(map(result));
        }
        return enrollments;
    }

    public Optional<Enrollment> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Registrasi WHERE id_registrasi = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Enrollment> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Registrasi WHERE id_mahasiswa = ? ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public List<Enrollment> findByCourseClassId(int courseClassId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Registrasi WHERE id_kelas_mata_kuliah = ? ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public boolean update(Enrollment enrollment) throws SQLException {
        String sql = "UPDATE Registrasi SET id_mahasiswa = ?, id_kelas_mata_kuliah = ?, nilai = ? WHERE id_registrasi = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setNullableInt(statement, 1, enrollment.getStudentId());
            setNullableInt(statement, 2, enrollment.getCourseClassId());
            statement.setString(3, enrollment.getGrade());
            statement.setInt(4, enrollment.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Registrasi WHERE id_registrasi = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) statement.setNull(index, Types.INTEGER);
        else statement.setInt(index, value);
    }

    private static Integer nullableInt(ResultSet result, String column) throws SQLException {
        int value = result.getInt(column);
        return result.wasNull() ? null : value;
    }

    private Enrollment map(ResultSet result) throws SQLException {
        return new Enrollment(result.getInt("id_registrasi"), nullableInt(result, "id_mahasiswa"),
                nullableInt(result, "id_kelas_mata_kuliah"), result.getString("nilai"));
    }
}
