package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.TaskGrade;

public class TaskGradeDAO extends SessionBoundDAO {
    public List<TaskGrade> findForCurrentLecturerClassAndTask(int courseClassId, int taskId) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT r.id_registrasi, r.id_mahasiswa, m.nim, m.nama_mahasiswa, "
                + "nt.id_nilai_tugas, nt.tanggal_kumpul, nt.nilai_tugas FROM registrasi r "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN tugas t ON t.id_kelas_mata_kuliah = k.id_kelas_mata_kuliah "
                + "LEFT JOIN nilai_tugas nt ON nt.id_registrasi = r.id_registrasi AND nt.id_tugas = t.id_tugas "
                + "WHERE k.id_dosen = ? AND k.id_kelas_mata_kuliah = ? AND t.id_tugas = ? ORDER BY m.nim";
        return findScopedGrades(sql, taskId, lecturerId, courseClassId);
    }

    public List<TaskGrade> findForCurrentStudentClassAndTask(int courseClassId, int taskId) throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT r.id_registrasi, r.id_mahasiswa, m.nim, m.nama_mahasiswa, "
                + "nt.id_nilai_tugas, nt.tanggal_kumpul, nt.nilai_tugas FROM registrasi r "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "JOIN tugas t ON t.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "LEFT JOIN nilai_tugas nt ON nt.id_registrasi = r.id_registrasi AND nt.id_tugas = t.id_tugas "
                + "WHERE r.id_mahasiswa = ? AND r.id_kelas_mata_kuliah = ? AND t.id_tugas = ? ORDER BY r.id_registrasi";
        return findScopedGrades(sql, taskId, studentId, courseClassId);
    }

    private List<TaskGrade> findScopedGrades(String sql, int taskId, int actorId, int courseClassId) throws SQLException {
        List<TaskGrade> grades = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, actorId);
            statement.setInt(2, courseClassId);
            statement.setInt(3, taskId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) grades.add(map(result, taskId));
            }
        }
        return grades;
    }

    public List<TaskGrade> findForClassAndTask(int courseClassId, int taskId) throws SQLException {
        try (Connection connection = openAdminConnection()) {
            requireTaskForClass(connection, courseClassId, taskId, false);
            String sql = "SELECT r.id_registrasi, r.id_mahasiswa, m.nim, m.nama_mahasiswa, "
                    + "nt.id_nilai_tugas, nt.tanggal_kumpul, nt.nilai_tugas "
                    + "FROM registrasi r JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                    + "LEFT JOIN nilai_tugas nt ON nt.id_registrasi = r.id_registrasi AND nt.id_tugas = ? "
                    + "WHERE r.id_kelas_mata_kuliah = ? ORDER BY m.nim, r.id_registrasi";
            List<TaskGrade> grades = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, taskId);
                statement.setInt(2, courseClassId);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) grades.add(map(result, taskId));
                }
            }
            return grades;
        }
    }

    public boolean saveForCurrentLecturerClass(int courseClassId, TaskGrade grade) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        if (grade == null || courseClassId <= 0 || grade.getTaskId() <= 0 || grade.getRegistrationId() <= 0) {
            throw new IllegalArgumentException("Select a valid class, task, and student registration.");
        }
        if (grade.getScore() != null && (!Double.isFinite(grade.getScore())
                || grade.getScore() < 0 || grade.getScore() > 100)) {
            throw new IllegalArgumentException("Task score must be between 0 and 100.");
        }
        try (Connection connection = openUserScopedConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!isLecturerAssigned(connection, courseClassId, lecturerId)) {
                    throw new SecurityException("Dosen tidak ditugaskan pada kelas ini.");
                }
                requireTaskForClass(connection, courseClassId, grade.getTaskId(), true);
                requireRegistrationForClass(connection, courseClassId, grade.getRegistrationId());
                Integer existingId = findExistingId(connection, grade.getTaskId(), grade.getRegistrationId());
                if (existingId == null) {
                    int newId = grade.getId() != null && grade.getId() > 0 ? grade.getId() : nextId(connection);
                    insert(connection, newId, grade);
                } else {
                    if (grade.getId() != null && !grade.getId().equals(existingId)) {
                        throw new IllegalStateException("This task record changed. Refresh the list and try again.");
                    }
                    update(connection, existingId, grade);
                }
                connection.commit();
                return true;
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

    private static boolean isLecturerAssigned(Connection connection, int courseClassId, int lecturerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM kelas_mata_kuliah WHERE id_kelas_mata_kuliah = ? AND id_dosen = ?")) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean saveForClass(int courseClassId, TaskGrade grade) throws SQLException {
        if (grade == null || courseClassId <= 0 || grade.getTaskId() <= 0 || grade.getRegistrationId() <= 0) {
            throw new IllegalArgumentException("Select a valid class, task, and student registration.");
        }
        if (grade.getScore() != null && (!Double.isFinite(grade.getScore())
                || grade.getScore() < 0 || grade.getScore() > 100)) {
            throw new IllegalArgumentException("Task score must be between 0 and 100.");
        }

        try (Connection connection = openAdminConnection()) {
            connection.setAutoCommit(false);
            try {
                requireTaskForClass(connection, courseClassId, grade.getTaskId(), true);
                requireRegistrationForClass(connection, courseClassId, grade.getRegistrationId());
                Integer existingId = findExistingId(connection, grade.getTaskId(), grade.getRegistrationId());
                if (existingId == null) {
                    int newId = grade.getId() != null && grade.getId() > 0 ? grade.getId() : nextId(connection);
                    insert(connection, newId, grade);
                } else {
                    if (grade.getId() != null && !grade.getId().equals(existingId)) {
                        throw new IllegalStateException("This task record changed. Refresh the list and try again.");
                    }
                    update(connection, existingId, grade);
                }
                connection.commit();
                return true;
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

    private static void requireTaskForClass(Connection connection, int courseClassId, int taskId,
            boolean lock) throws SQLException {
        String sql = "SELECT id_kelas_mata_kuliah FROM tugas WHERE id_tugas = ?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || result.getInt(1) != courseClassId) {
                    throw new IllegalArgumentException("The selected task does not belong to the selected course class.");
                }
            }
        }
    }

    private static void requireRegistrationForClass(Connection connection, int courseClassId,
            int registrationId) throws SQLException {
        String sql = "SELECT id_kelas_mata_kuliah FROM registrasi WHERE id_registrasi = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, registrationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || result.getInt(1) != courseClassId) {
                    throw new IllegalArgumentException("The student registration does not belong to the selected course class.");
                }
            }
        }
    }

    private static Integer findExistingId(Connection connection, int taskId, int registrationId) throws SQLException {
        String sql = "SELECT id_nilai_tugas FROM nilai_tugas WHERE id_tugas = ? AND id_registrasi = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, registrationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                int id = result.getInt(1);
                if (result.next()) {
                    throw new IllegalStateException("Duplicate records exist for this task and registration; resolve them before grading.");
                }
                return id;
            }
        }
    }

    private static int nextId(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_nilai_tugas), 0) + 1 FROM nilai_tugas FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private static void insert(Connection connection, int id, TaskGrade grade) throws SQLException {
        String sql = "INSERT INTO nilai_tugas (id_nilai_tugas, id_tugas, id_registrasi, tanggal_kumpul, nilai_tugas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setInt(2, grade.getTaskId());
            statement.setInt(3, grade.getRegistrationId());
            setNullableTimestamp(statement, 4, grade.getSubmissionDate());
            setNullableScore(statement, 5, grade.getScore());
            statement.executeUpdate();
        }
    }

    private static void update(Connection connection, int id, TaskGrade grade) throws SQLException {
        String sql = "UPDATE nilai_tugas SET tanggal_kumpul = ?, nilai_tugas = ? WHERE id_nilai_tugas = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setNullableTimestamp(statement, 1, grade.getSubmissionDate());
            setNullableScore(statement, 2, grade.getScore());
            statement.setInt(3, id);
            if (statement.executeUpdate() != 1) throw new SQLException("The task grade record no longer exists.");
        }
    }

    private static void setNullableTimestamp(PreparedStatement statement, int index,
            java.time.LocalDateTime value) throws SQLException {
        if (value == null) statement.setNull(index, Types.TIMESTAMP);
        else statement.setTimestamp(index, Timestamp.valueOf(value));
    }

    private static void setNullableScore(PreparedStatement statement, int index, Double value) throws SQLException {
        if (value == null) statement.setNull(index, Types.DECIMAL);
        else statement.setDouble(index, value);
    }

    private static TaskGrade map(ResultSet result, int taskId) throws SQLException {
        int recordIdValue = result.getInt("id_nilai_tugas");
        Integer recordId = result.wasNull() ? null : recordIdValue;
        Timestamp submission = result.getTimestamp("tanggal_kumpul");
        double scoreValue = result.getDouble("nilai_tugas");
        Double score = result.wasNull() ? null : scoreValue;
        return new TaskGrade(recordId, taskId, result.getInt("id_registrasi"),
                result.getInt("id_mahasiswa"), result.getString("nim"), result.getString("nama_mahasiswa"),
                submission == null ? null : submission.toLocalDateTime(), score);
    }
}
