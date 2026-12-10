package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Role;
import siakad.model.TranscriptEntry;
import siakad.security.SessionContext;

public class TranscriptDAO extends SessionBoundDAO {
    public List<TranscriptEntry> findGradedCourses(int studentId, Integer academicPeriodId) throws SQLException {
        Role role = SessionContext.requireSession().getRole();
        boolean admin = role == Role.ADMIN;
        if (!admin && (role != Role.MAHASISWA || studentId != SessionContext.requireStudentId())) {
            throw new SecurityException("Akses transkrip hanya untuk Admin atau mahasiswa pemilik data.");
        }
        if (studentId <= 0 || (academicPeriodId != null && academicPeriodId <= 0)) {
            throw new IllegalArgumentException("Identitas mahasiswa atau periode tidak valid.");
        }
        String sql = "SELECT p.id_periode_akademik, p.tahun_ajar, p.semester, mk.kode_mata_kuliah, "
                + "mk.nama_mata_kuliah, mk.jumlah_sks, r.nilai "
                + "FROM registrasi r "
                + "JOIN kelas_mata_kuliah k ON k.id_kelas_mata_kuliah = r.id_kelas_mata_kuliah "
                + "JOIN mata_kuliah mk ON mk.id_mata_kuliah = k.id_mata_kuliah "
                + "JOIN periode_akademik p ON p.id_periode_akademik = k.id_periode_akademik "
                + "WHERE r.id_mahasiswa = ? AND r.nilai IS NOT NULL AND TRIM(r.nilai) <> ''"
                + (academicPeriodId == null ? "" : " AND p.id_periode_akademik = ?")
                + " ORDER BY p.tahun_ajar, p.semester, mk.kode_mata_kuliah";
        List<TranscriptEntry> entries = new ArrayList<>();
        try (Connection connection = admin ? openAdminConnection() : openUserScopedConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            if (academicPeriodId != null) statement.setInt(2, academicPeriodId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(new TranscriptEntry(result.getInt("id_periode_akademik"),
                            result.getString("tahun_ajar"), result.getString("semester"),
                            result.getString("kode_mata_kuliah"), result.getString("nama_mata_kuliah"),
                            result.getInt("jumlah_sks"), result.getString("nilai")));
                }
            }
        }
        return entries;
    }
}
