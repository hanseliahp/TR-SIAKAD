package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.AcademicPeriod;

public class AcademicPeriodDAO {
    public boolean insert(AcademicPeriod period) throws SQLException {
        String sql = "INSERT INTO Periode_Akademik (id_periode_akademik, tahun_ajar, semester) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, period.getId());
            statement.setString(2, period.getAcademicYear());
            statement.setString(3, period.getSemester());
            return statement.executeUpdate() == 1;
        }
    }

    public List<AcademicPeriod> findAll() throws SQLException {
        String sql = "SELECT id_periode_akademik, tahun_ajar, semester FROM Periode_Akademik ORDER BY id_periode_akademik";
        List<AcademicPeriod> periods = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) periods.add(map(result));
        }
        return periods;
    }

    public Optional<AcademicPeriod> findById(int id) throws SQLException {
        String sql = "SELECT id_periode_akademik, tahun_ajar, semester FROM Periode_Akademik WHERE id_periode_akademik = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<AcademicPeriod> search(String keyword) throws SQLException {
        String sql = "SELECT id_periode_akademik, tahun_ajar, semester FROM Periode_Akademik WHERE tahun_ajar LIKE ? OR semester LIKE ? ORDER BY id_periode_akademik";
        List<AcademicPeriod> periods = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) periods.add(map(result));
            }
        }
        return periods;
    }

    public boolean update(AcademicPeriod period) throws SQLException {
        String sql = "UPDATE Periode_Akademik SET tahun_ajar = ?, semester = ? WHERE id_periode_akademik = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, period.getAcademicYear());
            statement.setString(2, period.getSemester());
            statement.setInt(3, period.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Periode_Akademik WHERE id_periode_akademik = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private AcademicPeriod map(ResultSet result) throws SQLException {
        return new AcademicPeriod(result.getInt("id_periode_akademik"), result.getString("tahun_ajar"), result.getString("semester"));
    }
}
