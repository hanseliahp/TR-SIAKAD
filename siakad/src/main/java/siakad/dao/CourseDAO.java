package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Course;

public class CourseDAO {
    public boolean insert(Course course) throws SQLException {
        String sql = "INSERT INTO mata_kuliah (id_mata_kuliah, id_program_studi, kode_mata_kuliah, nama_mata_kuliah, jumlah_sks) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, course.getId());
            setRequiredInt(statement, 2, course.getStudyProgramId());
            statement.setString(3, course.getCode());
            statement.setString(4, course.getName());
            statement.setInt(5, course.getCredits());
            return statement.executeUpdate() == 1;
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mata_kuliah";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public List<Course> findAll() throws SQLException {
        String sql = "SELECT id_mata_kuliah, id_program_studi, kode_mata_kuliah, nama_mata_kuliah, jumlah_sks FROM mata_kuliah ORDER BY id_mata_kuliah";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) courses.add(map(result));
        }
        return courses;
    }

    public Optional<Course> findById(int id) throws SQLException {
        String sql = "SELECT id_mata_kuliah, id_program_studi, kode_mata_kuliah, nama_mata_kuliah, jumlah_sks FROM mata_kuliah WHERE id_mata_kuliah = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Course> search(String keyword) throws SQLException {
        String sql = "SELECT id_mata_kuliah, id_program_studi, kode_mata_kuliah, nama_mata_kuliah, jumlah_sks FROM mata_kuliah "
                + "WHERE kode_mata_kuliah LIKE ? OR nama_mata_kuliah LIKE ? ORDER BY id_mata_kuliah";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) courses.add(map(result));
            }
        }
        return courses;
    }

    public List<Course> findByStudyProgramId(int studyProgramId) throws SQLException {
        String sql = "SELECT id_mata_kuliah, id_program_studi, kode_mata_kuliah, nama_mata_kuliah, jumlah_sks FROM mata_kuliah WHERE id_program_studi = ? ORDER BY id_mata_kuliah";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studyProgramId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) courses.add(map(result));
            }
        }
        return courses;
    }

    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE mata_kuliah SET id_program_studi = ?, kode_mata_kuliah = ?, nama_mata_kuliah = ?, jumlah_sks = ? WHERE id_mata_kuliah = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setRequiredInt(statement, 1, course.getStudyProgramId());
            statement.setString(2, course.getCode());
            statement.setString(3, course.getName());
            statement.setInt(4, course.getCredits());
            statement.setInt(5, course.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM mata_kuliah WHERE id_mata_kuliah = ?")) {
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

    private Course map(ResultSet result) throws SQLException {
        int studyProgramId = result.getInt("id_program_studi");
        Integer nullableStudyProgramId = result.wasNull() ? null : studyProgramId;
        return new Course(result.getInt("id_mata_kuliah"), nullableStudyProgramId,
                result.getString("kode_mata_kuliah"), result.getString("nama_mata_kuliah"), result.getInt("jumlah_sks"));
    }
}
