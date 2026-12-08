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

public class TaskDAO {
    private static final String COLUMNS = "id_tugas, id_kelas_mata_kuliah, judul_tugas, deskripsi, batas_pengumpulan";

    public boolean insert(Task task) throws SQLException {
        String sql = "INSERT INTO tugas (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, task);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Task> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM tugas ORDER BY id_tugas";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) tasks.add(map(result));
        }
        return tasks;
    }

    public List<Task> findByCourseClassId(int courseClassId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM tugas WHERE id_kelas_mata_kuliah = ? ORDER BY id_tugas";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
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
        try (Connection connection = DatabaseConnection.getConnection();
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
        try (Connection connection = DatabaseConnection.getConnection()) {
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
        try (Connection connection = DatabaseConnection.getConnection();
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
