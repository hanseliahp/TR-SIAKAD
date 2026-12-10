package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.ClassSchedule;

public class ClassScheduleDAO extends SessionBoundDAO {
    private static final String CLASS_ID = "id_kelas_mata_kuliah";
    private static final String TIME_ID = "id_waktu";

    public List<ClassSchedule> findSchedulesForCurrentLecturer() throws SQLException {
        int lecturerId = siakad.security.SessionContext.requireLecturerId();
        String sql = "SELECT DISTINCT j." + CLASS_ID + ", j." + TIME_ID + " FROM jadwal_kelas j "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = j." + CLASS_ID
                + " WHERE k.id_dosen = ? ORDER BY j." + CLASS_ID + ", j." + TIME_ID;
        return findScopedSchedules(sql, lecturerId);
    }

    public List<ClassSchedule> findSchedulesForCurrentStudent() throws SQLException {
        int studentId = siakad.security.SessionContext.requireStudentId();
        String sql = "SELECT DISTINCT j." + CLASS_ID + ", j." + TIME_ID + " FROM jadwal_kelas j "
                + "JOIN registrasi r ON r.id_kelas_mata_kuliah = j." + CLASS_ID
                + " WHERE r.id_mahasiswa = ? ORDER BY j." + CLASS_ID + ", j." + TIME_ID;
        return findScopedSchedules(sql, studentId);
    }

    private List<ClassSchedule> findScopedSchedules(String sql, int actorId) throws SQLException {
        List<ClassSchedule> schedules = new ArrayList<>();
        try (Connection connection = openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, actorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) schedules.add(map(result));
            }
        }
        return schedules;
    }

    public boolean insert(ClassSchedule schedule) throws SQLException {
        String sql = "INSERT INTO jadwal_kelas (" + CLASS_ID + ", " + TIME_ID + ") VALUES (?, ?)";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, schedule.getCourseClassId());
            statement.setInt(2, schedule.getTimeSlotId());
            return statement.executeUpdate() == 1;
        }
    }

    public List<ClassSchedule> findAll() throws SQLException {
        String sql = "SELECT " + CLASS_ID + ", " + TIME_ID + " FROM jadwal_kelas ORDER BY " + CLASS_ID + ", " + TIME_ID;
        List<ClassSchedule> schedules = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) schedules.add(map(result));
        }
        return schedules;
    }

    public Optional<ClassSchedule> findById(int courseClassId, int timeSlotId) throws SQLException {
        String sql = "SELECT " + CLASS_ID + ", " + TIME_ID + " FROM jadwal_kelas WHERE " + CLASS_ID + " = ? AND " + TIME_ID + " = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, timeSlotId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<ClassSchedule> findByCourseClassId(int courseClassId) throws SQLException {
        String sql = "SELECT " + CLASS_ID + ", " + TIME_ID + " FROM jadwal_kelas WHERE " + CLASS_ID + " = ? ORDER BY " + TIME_ID;
        List<ClassSchedule> schedules = new ArrayList<>();
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) schedules.add(map(result));
            }
        }
        return schedules;
    }

    public boolean hasConflict(int courseClassId, int timeSlotId) throws SQLException {
        String sql = "SELECT 1 FROM kelas_mata_kuliah candidate "
                + "JOIN waktu requested_time ON requested_time.id_waktu = ? "
                + "JOIN kelas_mata_kuliah existing_class ON existing_class.id_periode_akademik = candidate.id_periode_akademik "
                + "JOIN jadwal_kelas existing_schedule ON existing_schedule." + CLASS_ID + " = existing_class.id_kelas_mata_kuliah "
                + "JOIN waktu existing_time ON existing_time.id_waktu = existing_schedule." + TIME_ID + " "
                + "WHERE candidate.id_kelas_mata_kuliah = ? "
                + "AND candidate.id_periode_akademik IS NOT NULL "
                + "AND existing_time.hari = requested_time.hari "
                + "AND existing_time.pukul_mulai < requested_time.pukul_selesai "
                + "AND existing_time.pukul_selesai > requested_time.pukul_mulai "
                + "AND ((candidate.id_ruang_kelas IS NOT NULL AND candidate.id_ruang_kelas = existing_class.id_ruang_kelas) "
                + "OR (candidate.id_dosen IS NOT NULL AND candidate.id_dosen = existing_class.id_dosen)) LIMIT 1";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, timeSlotId);
            statement.setInt(2, courseClassId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean update(int oldCourseClassId, int oldTimeSlotId, ClassSchedule replacement) throws SQLException {
        String sql = "UPDATE jadwal_kelas SET " + CLASS_ID + " = ?, " + TIME_ID + " = ? WHERE " + CLASS_ID + " = ? AND " + TIME_ID + " = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, replacement.getCourseClassId());
            statement.setInt(2, replacement.getTimeSlotId());
            statement.setInt(3, oldCourseClassId);
            statement.setInt(4, oldTimeSlotId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int courseClassId, int timeSlotId) throws SQLException {
        String sql = "DELETE FROM jadwal_kelas WHERE " + CLASS_ID + " = ? AND " + TIME_ID + " = ?";
        try (Connection connection = openAdminConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseClassId);
            statement.setInt(2, timeSlotId);
            return statement.executeUpdate() == 1;
        }
    }

    private ClassSchedule map(ResultSet result) throws SQLException {
        return new ClassSchedule(result.getInt(CLASS_ID), result.getInt(TIME_ID));
    }
}
