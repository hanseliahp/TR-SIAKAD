package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.CourseClass;

public class CourseClassDAO extends SessionBoundDAO {
    private static final String COLUMNS = "id_kelas_mata_kuliah, id_mata_kuliah, id_dosen, id_ruang_kelas, id_periode_akademik";

    public List<CourseClass> findClassesForCurrentLecturer() throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT " + COLUMNS + " FROM kelas_mata_kuliah WHERE id_dosen = ? ORDER BY id_kelas_mata_kuliah";
        List<CourseClass> classes = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) classes.add(map(result));
            }
        }
        return classes;
    }

    public List<CourseClass> findClassesForCurrentStudent() throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT DISTINCT k.id_kelas_mata_kuliah, k.id_mata_kuliah, k.id_dosen, "
                + "k.id_ruang_kelas, k.id_periode_akademik FROM kelas_mata_kuliah k "
                + "JOIN registrasi r ON r.id_kelas_mata_kuliah = k.id_kelas_mata_kuliah "
                + "WHERE r.id_mahasiswa = ? ORDER BY k.id_kelas_mata_kuliah";
        List<CourseClass> classes = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) classes.add(map(result));
            }
        }
        return classes;
    }

    public boolean insert(CourseClass courseClass) throws SQLException {
        String sql = "INSERT INTO kelas_mata_kuliah (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClass.getId());
            setRequiredInt(statement, 2, courseClass.getCourseId());
            setRequiredInt(statement, 3, courseClass.getLecturerId());
            setRequiredInt(statement, 4, courseClass.getClassroomId());
            setRequiredInt(statement, 5, courseClass.getAcademicPeriodId());
            return statement.executeUpdate() == 1;
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM kelas_mata_kuliah";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public List<CourseClass> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM kelas_mata_kuliah ORDER BY id_kelas_mata_kuliah";
        List<CourseClass> classes = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) classes.add(map(result));
        }
        return classes;
    }

    public Optional<CourseClass> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM kelas_mata_kuliah WHERE id_kelas_mata_kuliah = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<CourseClass> findByAcademicPeriodId(int academicPeriodId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM kelas_mata_kuliah WHERE id_periode_akademik = ? ORDER BY id_kelas_mata_kuliah";
        List<CourseClass> classes = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) classes.add(map(result));
            }
        }
        return classes;
    }

    public boolean update(CourseClass courseClass) throws SQLException {
        String sql = "UPDATE kelas_mata_kuliah SET id_mata_kuliah = ?, id_dosen = ?, id_ruang_kelas = ?, id_periode_akademik = ? WHERE id_kelas_mata_kuliah = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setRequiredInt(statement, 1, courseClass.getCourseId());
            setRequiredInt(statement, 2, courseClass.getLecturerId());
            setRequiredInt(statement, 3, courseClass.getClassroomId());
            setRequiredInt(statement, 4, courseClass.getAcademicPeriodId());
            statement.setInt(5, courseClass.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM kelas_mata_kuliah WHERE id_kelas_mata_kuliah = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void setRequiredInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("All course-class relationships are required.");
        }
        statement.setInt(index, value);
    }

    private static Integer nullableInt(ResultSet result, String column) throws SQLException {
        int value = result.getInt(column);
        return result.wasNull() ? null : value;
    }

    private CourseClass map(ResultSet result) throws SQLException {
        return new CourseClass(result.getInt("id_kelas_mata_kuliah"), nullableInt(result, "id_mata_kuliah"),
                nullableInt(result, "id_dosen"), nullableInt(result, "id_ruang_kelas"), nullableInt(result, "id_periode_akademik"));
    }
}
