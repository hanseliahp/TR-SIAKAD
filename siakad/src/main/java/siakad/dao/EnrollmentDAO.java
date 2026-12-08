package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
            setRequiredInt(statement, 2, enrollment.getStudentId());
            setRequiredInt(statement, 3, enrollment.getCourseClassId());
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

    public List<Enrollment> findByAcademicPeriodId(int academicPeriodId) throws SQLException {
        String sql = "SELECT r." + COLUMNS.replace(", ", ", r.") + " FROM Registrasi r "
                + "JOIN Kelas_Mata_Kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "WHERE k.id_periode_akademik = ? ORDER BY r.id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public boolean existsForStudentAndClass(int studentId, int courseClassId, int excludedRegistrationId) throws SQLException {
        String sql = "SELECT 1 FROM Registrasi WHERE id_mahasiswa = ? AND id_kelas_mata_kuliah = ? "
                + "AND id_registrasi <> ? LIMIT 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setInt(2, courseClassId);
            statement.setInt(3, excludedRegistrationId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean update(Enrollment enrollment) throws SQLException {
        String sql = "UPDATE Registrasi SET id_mahasiswa = ?, id_kelas_mata_kuliah = ?, nilai = ? WHERE id_registrasi = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Throwable failure = null;
            try {
                Integer[] original = findStudentAndClassForUpdate(connection, enrollment.getId());
                if (original == null) {
                    connection.rollback();
                    return false;
                }
                if ((!original[0].equals(enrollment.getStudentId())
                        || !original[1].equals(enrollment.getCourseClassId()))
                        && hasTaskGrades(connection, enrollment.getId())) {
                    throw new IllegalStateException("A registration with task records cannot be reassigned to another student or class.");
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    setRequiredInt(statement, 1, enrollment.getStudentId());
                    setRequiredInt(statement, 2, enrollment.getCourseClassId());
                    statement.setString(3, enrollment.getGrade());
                    statement.setInt(4, enrollment.getId());
                    boolean updated = statement.executeUpdate() == 1;
                    connection.commit();
                    return updated;
                }
            } catch (SQLException | RuntimeException exception) {
                failure = exception;
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            } finally {
                try {
                    connection.setAutoCommit(autoCommit);
                } catch (SQLException restoreException) {
                    if (failure != null) failure.addSuppressed(restoreException);
                    else throw restoreException;
                }
            }
        }
    }

    private static Integer[] findStudentAndClassForUpdate(Connection connection, int registrationId) throws SQLException {
        String sql = "SELECT id_mahasiswa, id_kelas_mata_kuliah FROM Registrasi WHERE id_registrasi = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, registrationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return new Integer[]{result.getInt("id_mahasiswa"), result.getInt("id_kelas_mata_kuliah")};
            }
        }
    }

    private static boolean hasTaskGrades(Connection connection, int registrationId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM nilai_tugas WHERE id_registrasi = ? LIMIT 1")) {
            statement.setInt(1, registrationId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Registrasi WHERE id_registrasi = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void setRequiredInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Student and course class are required for an enrollment.");
        }
        statement.setInt(index, value);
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
