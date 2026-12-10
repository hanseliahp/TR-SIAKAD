package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.Task;

public class TaskDAO extends SessionBoundDAO {
    private static final String COLUMNS = "id_tugas, id_kelas_mata_kuliah, judul_tugas, deskripsi, batas_pengumpulan";

    public List<Task> findTasksForCurrentLecturer() throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT t." + COLUMNS.replace(", ", ", t.") + " FROM tugas t "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = t.id_kelas_mata_kuliah "
                + "WHERE k.id_dosen = ? ORDER BY t.id_tugas";
        return findScopedTasks(sql, lecturerId);
    }

    public List<Task> findTasksForCurrentStudent() throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT DISTINCT t." + COLUMNS.replace(", ", ", t.") + " FROM tugas t "
                + "JOIN registrasi r ON r.id_kelas_mata_kuliah = t.id_kelas_mata_kuliah "
                + "WHERE r.id_mahasiswa = ? ORDER BY t.id_tugas";
        return findScopedTasks(sql, studentId);
    }

    public List<Task> findTasksForCurrentLecturerInClass(int courseClassId) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT t." + COLUMNS.replace(", ", ", t.") + " FROM tugas t "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = t.id_kelas_mata_kuliah "
                + "WHERE t.id_kelas_mata_kuliah = ? AND k.id_dosen = ? ORDER BY t.id_tugas";
        return findScopedTasks(sql, courseClassId, lecturerId);
    }

    public List<Task> findTasksForCurrentStudentInClass(int courseClassId) throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT DISTINCT t." + COLUMNS.replace(", ", ", t.") + " FROM tugas t "
                + "JOIN registrasi r ON r.id_kelas_mata_kuliah = t.id_kelas_mata_kuliah "
                + "WHERE t.id_kelas_mata_kuliah = ? AND r.id_mahasiswa = ? ORDER BY t.id_tugas";
        return findScopedTasks(sql, courseClassId, studentId);
    }

    private List<Task> findScopedTasks(String sql, int actorId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, actorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) tasks.add(map(result));
            }
        }
        return tasks;
    }

    private List<Task> findScopedTasks(String sql, int classId, int actorId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classId);
            statement.setInt(2, actorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) tasks.add(map(result));
            }
        }
        return tasks;
    }

    public boolean isClassAssignedToCurrentLecturer(int courseClassId) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM kelas_mata_kuliah WHERE id_kelas_mata_kuliah = ? AND id_dosen = ?")) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean insertForCurrentLecturer(Task task) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "INSERT INTO tugas (" + COLUMNS + ") SELECT ?, k.id_kelas_mata_kuliah, ?, ?, ? "
                + "FROM kelas_mata_kuliah k WHERE k.id_kelas_mata_kuliah = ? AND k.id_dosen = ?";
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, task.getId());
            statement.setString(2, task.getTitle());
            statement.setString(3, task.getDescription());
            statement.setTimestamp(4, Timestamp.valueOf(task.getDeadline()));
            statement.setInt(5, task.getCourseClassId());
            statement.setInt(6, lecturerId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateForCurrentLecturer(Task task) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "UPDATE tugas SET id_kelas_mata_kuliah = ?, judul_tugas = ?, deskripsi = ?, batas_pengumpulan = ? "
                + "WHERE id_tugas = ? AND EXISTS (SELECT 1 FROM kelas_mata_kuliah k "
                + "WHERE k.id_kelas_mata_kuliah = tugas.id_kelas_mata_kuliah AND k.id_dosen = ?)";
        try (Connection connection = openUserScopedConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Throwable failure = null;
            try {
                Integer oldClassId = findClassIdForUpdate(connection, task.getId());
                if (oldClassId == null || !isLecturerAssigned(connection, oldClassId, lecturerId)
                        || !isLecturerAssigned(connection, task.getCourseClassId(), lecturerId)) {
                    throw new SecurityException("Dosen tidak ditugaskan pada kelas tugas ini.");
                }
                if (!oldClassId.equals(task.getCourseClassId()) && hasGradeRecords(connection, task.getId())) {
                    throw new IllegalStateException("A task with submission/grade records cannot be moved to another course class.");
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, task.getCourseClassId());
                    statement.setString(2, task.getTitle());
                    statement.setString(3, task.getDescription());
                    statement.setTimestamp(4, Timestamp.valueOf(task.getDeadline()));
                    statement.setInt(5, task.getId());
                    statement.setInt(6, lecturerId);
                    boolean updated = statement.executeUpdate() == 1;
                    connection.commit();
                    return updated;
                }
            } catch (SQLException | RuntimeException exception) {
                failure = exception;
                try { connection.rollback(); } catch (SQLException rollbackException) { exception.addSuppressed(rollbackException); }
                throw exception;
            } finally {
                try { connection.setAutoCommit(autoCommit); }
                catch (SQLException restoreException) {
                    if (failure != null) failure.addSuppressed(restoreException);
                    else throw restoreException;
                }
            }
        }
    }

    public boolean deleteForCurrentLecturer(int id) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "DELETE FROM tugas WHERE id_tugas = ? AND EXISTS (SELECT 1 FROM kelas_mata_kuliah k "
                + "WHERE k.id_kelas_mata_kuliah = tugas.id_kelas_mata_kuliah AND k.id_dosen = ?)";
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setInt(2, lecturerId);
            return statement.executeUpdate() == 1;
        }
    }

    private static boolean isLecturerAssigned(Connection connection, int courseClassId, int lecturerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM kelas_mata_kuliah WHERE id_kelas_mata_kuliah = ? AND id_dosen = ?")) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, lecturerId);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    public boolean insert(Task task) throws SQLException {
        String sql = "INSERT INTO tugas (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, task);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Task> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM tugas ORDER BY id_tugas";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) tasks.add(map(result));
        }
        return tasks;
    }

    public List<Task> findByCourseClassId(int courseClassId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM tugas WHERE id_kelas_mata_kuliah = ? ORDER BY id_tugas";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) tasks.add(map(result));
            }
        }
        return tasks;
    }

    public Optional<Task> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM tugas WHERE id_tugas = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public boolean update(Task task) throws SQLException {
        String sql = "UPDATE tugas SET id_kelas_mata_kuliah = ?, judul_tugas = ?, deskripsi = ?, "
                + "batas_pengumpulan = ? WHERE id_tugas = ?";
        try (Connection connection = openAdminConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Throwable failure = null;
            try {
                Integer oldClassId = findClassIdForUpdate(connection, task.getId());
                if (oldClassId == null) {
                    connection.rollback();
                    return false;
                }
                if (oldClassId != task.getCourseClassId() && hasGradeRecords(connection, task.getId())) {
                    throw new IllegalStateException("A task with submission/grade records cannot be moved to another course class.");
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, task.getCourseClassId());
                    statement.setString(2, task.getTitle());
                    statement.setString(3, task.getDescription());
                    statement.setTimestamp(4, Timestamp.valueOf(task.getDeadline()));
                    statement.setInt(5, task.getId());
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

    private static Integer findClassIdForUpdate(Connection connection, int taskId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id_kelas_mata_kuliah FROM tugas WHERE id_tugas = ? FOR UPDATE")) {
            statement.setInt(1, taskId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : null;
            }
        }
    }

    private static boolean hasGradeRecords(Connection connection, int taskId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM nilai_tugas WHERE id_tugas = ? LIMIT 1")) {
            statement.setInt(1, taskId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM tugas WHERE id_tugas = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void bind(PreparedStatement statement, Task task) throws SQLException {
        statement.setInt(1, task.getId());
        statement.setInt(2, task.getCourseClassId());
        statement.setString(3, task.getTitle());
        statement.setString(4, task.getDescription());
        statement.setTimestamp(5, Timestamp.valueOf(task.getDeadline()));
    }

    private static Task map(ResultSet result) throws SQLException {
        Timestamp deadline = result.getTimestamp("batas_pengumpulan");
        return new Task(result.getInt("id_tugas"), result.getInt("id_kelas_mata_kuliah"),
                result.getString("judul_tugas"), result.getString("deskripsi"),
                deadline == null ? null : deadline.toLocalDateTime());
    }
}
