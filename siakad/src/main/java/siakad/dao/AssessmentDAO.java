package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import siakad.db.DatabaseConnection;
import siakad.model.GradeEntry;

public class AssessmentDAO extends SessionBoundDAO {
    public List<GradeEntry> findStudentsForCurrentLecturerClass(int courseClassId) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT r.id_registrasi, m.id_mahasiswa, m.nim, m.nama_mahasiswa, "
                + "AVG(nt.nilai_tugas) AS rata_rata_tugas, r.nilai FROM registrasi r "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "LEFT JOIN tugas t ON t.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "LEFT JOIN nilai_tugas nt ON nt.id_tugas = t.id_tugas AND nt.id_registrasi = r.id_registrasi "
                + "WHERE r.id_kelas_mata_kuliah = ? AND k.id_dosen = ? "
                + "GROUP BY r.id_registrasi, m.id_mahasiswa, m.nim, m.nama_mahasiswa, r.nilai "
                + "ORDER BY m.nim, r.id_registrasi";
        return findGradeEntries(sql, courseClassId, lecturerId);
    }

    private List<GradeEntry> findGradeEntries(String sql, int courseClassId, int lecturerId) throws SQLException {
        List<GradeEntry> rows = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    double average = result.getDouble("rata_rata_tugas");
                    Double nullableAverage = result.wasNull() ? null : average;
                    rows.add(new GradeEntry(result.getInt("id_registrasi"), result.getInt("id_mahasiswa"),
                            result.getString("nim"), result.getString("nama_mahasiswa"), nullableAverage,
                            result.getString("nilai")));
                }
            }
        }
        return rows;
    }

    public List<GradeEntry> findStudentsForClass(int courseClassId) throws SQLException {
        String sql = "SELECT r.id_registrasi, m.id_mahasiswa, m.nim, m.nama_mahasiswa, "
                + "AVG(nt.nilai_tugas) AS rata_rata_tugas, r.nilai "
                + "FROM registrasi r JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "LEFT JOIN tugas t ON t.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "LEFT JOIN nilai_tugas nt ON nt.id_tugas = t.id_tugas AND nt.id_registrasi = r.id_registrasi "
                + "WHERE r.id_kelas_mata_kuliah = ? "
                + "GROUP BY r.id_registrasi, m.id_mahasiswa, m.nim, m.nama_mahasiswa, r.nilai "
                + "ORDER BY m.nim, r.id_registrasi";
        List<GradeEntry> rows = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    double average = result.getDouble("rata_rata_tugas");
                    Double nullableAverage = result.wasNull() ? null : average;
                    rows.add(new GradeEntry(result.getInt("id_registrasi"), result.getInt("id_mahasiswa"),
                            result.getString("nim"), result.getString("nama_mahasiswa"), nullableAverage,
                            result.getString("nilai")));
                }
            }
        }
        return rows;
    }

    public void saveFinalGradesForCurrentLecturerClass(int courseClassId, Map<Integer, String> grades) throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "UPDATE registrasi SET nilai = ? WHERE id_registrasi = ? AND id_kelas_mata_kuliah = ? "
                + "AND EXISTS (SELECT 1 FROM kelas_mata_kuliah k WHERE k.id_kelas_mata_kuliah = registrasi.id_kelas_mata_kuliah "
                + "AND k.id_dosen = ?)";
        try (Connection connection = openUserScopedConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Throwable failure = null;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Map.Entry<Integer, String> entry : grades.entrySet()) {
                    if (entry.getValue() == null) statement.setNull(1, Types.VARCHAR);
                    else statement.setString(1, entry.getValue());
                    statement.setInt(2, entry.getKey());
                    statement.setInt(3, courseClassId);
                    statement.setInt(4, lecturerId);
                    if (statement.executeUpdate() != 1) {
                        throw new SecurityException("Registrasi tidak ditemukan pada kelas yang diampu dosen ini.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                failure = exception;
                try { connection.rollback(); } catch (SQLException rollbackException) { exception.addSuppressed(rollbackException); }
                throw exception;
            } finally {
                try { connection.setAutoCommit(originalAutoCommit); }
                catch (SQLException restoreException) {
                    if (failure != null) failure.addSuppressed(restoreException);
                    else throw restoreException;
                }
            }
        }
    }

    public void saveFinalGrades(int courseClassId, Map<Integer, String> grades) throws SQLException {
        String sql = "UPDATE registrasi SET nilai = ? WHERE id_registrasi = ? AND id_kelas_mata_kuliah = ?";
        try (Connection connection = openAdminConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Throwable failure = null;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Map.Entry<Integer, String> entry : grades.entrySet()) {
                    if (entry.getValue() == null) statement.setNull(1, Types.VARCHAR);
                    else statement.setString(1, entry.getValue());
                    statement.setInt(2, entry.getKey());
                    statement.setInt(3, courseClassId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Data registrasi berubah sebelum nilai disimpan.");
                    }
                }
                connection.commit();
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
                    connection.setAutoCommit(originalAutoCommit);
                } catch (SQLException restoreException) {
                    if (failure != null) failure.addSuppressed(restoreException);
                    else throw restoreException;
                }
            }
        }
    }
}
