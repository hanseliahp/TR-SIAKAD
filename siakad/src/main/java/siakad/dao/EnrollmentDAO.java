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
import siakad.model.EnrollmentRow;

public class EnrollmentDAO extends SessionBoundDAO {
    private static final String COLUMNS = "id_registrasi, id_mahasiswa, id_kelas_mata_kuliah, nilai";

    public List<EnrollmentRow> findRosterForCurrentLecturer(int courseClassId) throws SQLException {
        if (courseClassId <= 0) throw new IllegalArgumentException("Pilih kelas mata kuliah yang valid.");
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT r.id_registrasi, m.id_mahasiswa, k.id_kelas_mata_kuliah, m.nama_mahasiswa, m.nim, "
                + "mk.kode_mata_kuliah, mk.nama_mata_kuliah, mk.jumlah_sks, d.nama_dosen, "
                + "w.hari, w.pukul_mulai, w.pukul_selesai, r.nilai FROM registrasi r "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "LEFT JOIN dosen d ON d.id_dosen = k.id_dosen "
                + "LEFT JOIN jadwal_kelas j ON j.id_kelas_mata_kuliah = k.id_kelas_mata_kuliah "
                + "LEFT JOIN waktu w ON w.id_waktu = j.id_waktu "
                + "WHERE r.id_kelas_mata_kuliah = ? AND k.id_dosen = ? ORDER BY m.nim";
        List<EnrollmentRow> rows = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, lecturerId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) rows.add(new EnrollmentRow(result.getInt("id_registrasi"),
                        result.getInt("id_mahasiswa"), result.getInt("id_kelas_mata_kuliah"), result.getString("nama_mahasiswa"), result.getString("nim"),
                        result.getString("kode_mata_kuliah"), result.getString("nama_mata_kuliah"),
                        result.getInt("jumlah_sks"), result.getString("nama_dosen"), result.getString("hari"),
                        result.getString("pukul_mulai"), result.getString("pukul_selesai"), result.getString("nilai")));
            }
        }
        return rows;
    }

    public List<Enrollment> findOwnEnrollments() throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT " + COLUMNS + " FROM registrasi WHERE id_mahasiswa = ? ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public int ownTotalCreditsForPeriod(int academicPeriodId) throws SQLException {
        if (academicPeriodId <= 0) throw new IllegalArgumentException("Pilih periode akademik yang valid.");
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT COALESCE(SUM(mk.jumlah_sks), 0) FROM registrasi r "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "WHERE r.id_mahasiswa = ? AND k.id_periode_akademik = ?";
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setInt(2, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    public boolean insert(Enrollment enrollment) throws SQLException {
        String sql = "INSERT INTO registrasi (" + COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollment.getId());
            setRequiredInt(statement, 2, enrollment.getStudentId());
            setRequiredInt(statement, 3, enrollment.getCourseClassId());
            statement.setString(4, enrollment.getGrade());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Enrollment> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registrasi ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) enrollments.add(map(result));
        }
        return enrollments;
    }

    public Optional<Enrollment> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registrasi WHERE id_registrasi = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Enrollment> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registrasi WHERE id_mahasiswa = ? ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public List<Enrollment> findByCourseClassId(int courseClassId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM registrasi WHERE id_kelas_mata_kuliah = ? ORDER BY id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public List<Enrollment> findByAcademicPeriodId(int academicPeriodId) throws SQLException {
        String sql = "SELECT r." + COLUMNS.replace(", ", ", r.") + " FROM registrasi r "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "WHERE k.id_periode_akademik = ? ORDER BY r.id_registrasi";
        List<Enrollment> enrollments = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) enrollments.add(map(result));
            }
        }
        return enrollments;
    }

    public boolean existsForStudentAndClass(int studentId, int courseClassId, int excludedRegistrationId) throws SQLException {
        String sql = "SELECT 1 FROM registrasi WHERE id_mahasiswa = ? AND id_kelas_mata_kuliah = ? "
                + "AND id_registrasi <> ? LIMIT 1";
        try (Connection connection = openAdminConnection();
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
        String sql = "UPDATE registrasi SET id_mahasiswa = ?, id_kelas_mata_kuliah = ?, nilai = ? WHERE id_registrasi = ?";
        try (Connection connection = openAdminConnection()) {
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
        String sql = "SELECT id_mahasiswa, id_kelas_mata_kuliah FROM registrasi WHERE id_registrasi = ? FOR UPDATE";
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

    public java.util.Optional<String> findScheduleConflict(int studentId, int candidateClassId) throws SQLException {
        String sql = "SELECT mk.nama_mata_kuliah FROM registrasi r "
                + "JOIN kelas_mata_kuliah existing_class ON existing_class.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = existing_class.id_mata_kuliah "
                + "JOIN jadwal_kelas existing_schedule ON existing_schedule.id_kelas_mata_kuliah = existing_class.id_kelas_mata_kuliah "
                + "JOIN waktu existing_time ON existing_time.id_waktu = existing_schedule.id_waktu "
                + "JOIN kelas_mata_kuliah candidate ON candidate.id_periode_akademik = existing_class.id_periode_akademik "
                + "JOIN jadwal_kelas candidate_schedule ON candidate_schedule.id_kelas_mata_kuliah = candidate.id_kelas_mata_kuliah "
                + "JOIN waktu candidate_time ON candidate_time.id_waktu = candidate_schedule.id_waktu "
                + "WHERE r.id_mahasiswa = ? AND candidate.id_kelas_mata_kuliah = ? "
                + "AND existing_class.id_kelas_mata_kuliah <> candidate.id_kelas_mata_kuliah "
                + "AND existing_time.hari = candidate_time.hari "
                + "AND existing_time.pukul_mulai < candidate_time.pukul_selesai "
                + "AND existing_time.pukul_selesai > candidate_time.pukul_mulai LIMIT 1";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setInt(2, candidateClassId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(result.getString("nama_mata_kuliah")) : Optional.empty();
            }
        }
    }

    public int totalCreditsForPeriod(int studentId, int academicPeriodId, int excludedRegistrationId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(mk.jumlah_sks), 0) AS total_sks FROM registrasi r "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "WHERE r.id_mahasiswa = ? AND k.id_periode_akademik = ? AND r.id_registrasi <> ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setInt(2, academicPeriodId);
            statement.setInt(3, excludedRegistrationId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt("total_sks");
            }
        }
    }

    public List<EnrollmentRow> findOwnDetailed(Integer academicPeriodId) throws SQLException {
        if (academicPeriodId != null && academicPeriodId <= 0) throw new IllegalArgumentException("Periode tidak valid.");
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT r.id_registrasi, m.id_mahasiswa, k.id_kelas_mata_kuliah, m.nama_mahasiswa, m.nim, "
                + "mk.kode_mata_kuliah, mk.nama_mata_kuliah, mk.jumlah_sks, d.nama_dosen, "
                + "w.hari, w.pukul_mulai, w.pukul_selesai, r.nilai FROM registrasi r "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "LEFT JOIN dosen d ON d.id_dosen = k.id_dosen "
                + "LEFT JOIN jadwal_kelas j ON j.id_kelas_mata_kuliah = k.id_kelas_mata_kuliah "
                + "LEFT JOIN waktu w ON w.id_waktu = j.id_waktu WHERE r.id_mahasiswa = ?"
                + (academicPeriodId == null ? "" : " AND k.id_periode_akademik = ?")
                + " ORDER BY mk.kode_mata_kuliah, w.hari, w.pukul_mulai";
        List<EnrollmentRow> rows = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            if (academicPeriodId != null) statement.setInt(2, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) rows.add(new EnrollmentRow(result.getInt("id_registrasi"),
                        result.getInt("id_mahasiswa"), result.getInt("id_kelas_mata_kuliah"), result.getString("nama_mahasiswa"), result.getString("nim"),
                        result.getString("kode_mata_kuliah"), result.getString("nama_mata_kuliah"),
                        result.getInt("jumlah_sks"), result.getString("nama_dosen"), result.getString("hari"),
                        result.getString("pukul_mulai"), result.getString("pukul_selesai"), result.getString("nilai")));
            }
        }
        return rows;
    }

    public List<EnrollmentRow> findDetailed(Integer academicPeriodId, Integer studentId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT r.id_registrasi, m.id_mahasiswa, k.id_kelas_mata_kuliah, m.nama_mahasiswa, m.nim, "
                + "mk.kode_mata_kuliah, mk.nama_mata_kuliah, mk.jumlah_sks, d.nama_dosen, "
                + "w.hari, w.pukul_mulai, w.pukul_selesai, r.nilai FROM registrasi r "
                + "JOIN mahasiswa m ON m.id_mahasiswa = r.id_mahasiswa "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "LEFT JOIN dosen d ON d.id_dosen = k.id_dosen "
                + "LEFT JOIN jadwal_kelas j ON j.id_kelas_mata_kuliah = k.id_kelas_mata_kuliah "
                + "LEFT JOIN waktu w ON w.id_waktu = j.id_waktu WHERE 1 = 1");
        if (academicPeriodId != null) sql.append(" AND k.id_periode_akademik = ?");
        if (studentId != null) sql.append(" AND r.id_mahasiswa = ?");
        sql.append(" ORDER BY m.nim, mk.kode_mata_kuliah, w.hari, w.pukul_mulai");
        List<EnrollmentRow> rows = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (academicPeriodId != null) statement.setInt(parameter++, academicPeriodId);
            if (studentId != null) statement.setInt(parameter, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) rows.add(new EnrollmentRow(result.getInt("id_registrasi"),
                        result.getInt("id_mahasiswa"), result.getInt("id_kelas_mata_kuliah"), result.getString("nama_mahasiswa"), result.getString("nim"),
                        result.getString("kode_mata_kuliah"), result.getString("nama_mata_kuliah"),
                        result.getInt("jumlah_sks"), result.getString("nama_dosen"), result.getString("hari"),
                        result.getString("pukul_mulai"), result.getString("pukul_selesai"), result.getString("nilai")));
            }
        }
        return rows;
    }

    public boolean deleteSafely(int id) throws SQLException {
        try (Connection connection = openAdminConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            Throwable failure = null;
            try {
                connection.setAutoCommit(false);
                String grade;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT nilai FROM registrasi WHERE id_registrasi = ? FOR UPDATE")) {
                    statement.setInt(1, id);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        grade = result.getString("nilai");
                    }
                }
                if (grade != null && !grade.isBlank()) {
                    throw new IllegalStateException("registrasi yang sudah memiliki nilai huruf tidak dapat dihapus.");
                }
                if (hasTaskGrades(connection, id)) {
                    throw new IllegalStateException("registrasi yang sudah memiliki nilai tugas tidak dapat dihapus.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM registrasi WHERE id_registrasi = ?")) {
                    statement.setInt(1, id);
                    boolean deleted = statement.executeUpdate() == 1;
                    connection.commit();
                    return deleted;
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

    public boolean delete(int id) throws SQLException {
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM registrasi WHERE id_registrasi = ?")) {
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
