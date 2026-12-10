package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.TimeSlot;

public class TimeSlotDAO {
    public boolean insert(TimeSlot slot) throws SQLException {
        String sql = "INSERT INTO waktu (id_waktu, hari, pukul_mulai, pukul_selesai) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, slot.getId());
            statement.setString(2, slot.getDay());
            statement.setTime(3, Time.valueOf(slot.getStartTime()));
            statement.setTime(4, Time.valueOf(slot.getEndTime()));
            return statement.executeUpdate() == 1;
        }
    }

    public List<TimeSlot> findAll() throws SQLException {
        String sql = "SELECT id_waktu, hari, pukul_mulai, pukul_selesai FROM waktu ORDER BY id_waktu";
        List<TimeSlot> slots = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) slots.add(map(result));
        }
        return slots;
    }

    public Optional<TimeSlot> findById(int id) throws SQLException {
        String sql = "SELECT id_waktu, hari, pukul_mulai, pukul_selesai FROM waktu WHERE id_waktu = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<TimeSlot> search(String keyword) throws SQLException {
        String sql = "SELECT id_waktu, hari, pukul_mulai, pukul_selesai FROM waktu WHERE hari LIKE ? ORDER BY id_waktu";
        List<TimeSlot> slots = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) slots.add(map(result));
            }
        }
        return slots;
    }

    public boolean update(TimeSlot slot) throws SQLException {
        String sql = "UPDATE waktu SET hari = ?, pukul_mulai = ?, pukul_selesai = ? WHERE id_waktu = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slot.getDay());
            statement.setTime(2, Time.valueOf(slot.getStartTime()));
            statement.setTime(3, Time.valueOf(slot.getEndTime()));
            statement.setInt(4, slot.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM waktu WHERE id_waktu = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private TimeSlot map(ResultSet result) throws SQLException {
        return new TimeSlot(result.getInt("id_waktu"), result.getString("hari"),
                result.getTime("pukul_mulai").toLocalTime(), result.getTime("pukul_selesai").toLocalTime());
    }
}
