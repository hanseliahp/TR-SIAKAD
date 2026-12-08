package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.db.DatabaseConnection;
import siakad.model.StudyProgram;

public class StudyProgramDAO {
    public boolean insert(StudyProgram program) throws SQLException {
        String sql = "INSERT INTO Program_Studi (id_program_studi, kode_program_studi, program_studi, id_fakultas, biaya_sks) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, program.getId());
            statement.setString(2, program.getProgramCode());
            statement.setString(3, program.getName());
            setRequiredInt(statement, 4, program.getFacultyId());
            statement.setInt(5, program.getCostPerCredit());
            return statement.executeUpdate() == 1;
        }
    }

    public List<StudyProgram> findAll() throws SQLException {
        String sql = "SELECT id_program_studi, kode_program_studi, program_studi, id_fakultas, biaya_sks FROM Program_Studi ORDER BY id_program_studi";
        List<StudyProgram> programs = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) programs.add(map(result));
        }
        return programs;
    }

    public Optional<StudyProgram> findById(int id) throws SQLException {
        String sql = "SELECT id_program_studi, kode_program_studi, program_studi, id_fakultas, biaya_sks FROM Program_Studi WHERE id_program_studi = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<StudyProgram> search(String keyword) throws SQLException {
        String sql = "SELECT id_program_studi, kode_program_studi, program_studi, id_fakultas, biaya_sks FROM Program_Studi "
                + "WHERE kode_program_studi LIKE ? OR program_studi LIKE ? ORDER BY id_program_studi";
        List<StudyProgram> programs = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) programs.add(map(result));
            }
        }
        return programs;
    }

    public boolean update(StudyProgram program) throws SQLException {
        String sql = "UPDATE Program_Studi SET kode_program_studi = ?, program_studi = ?, id_fakultas = ?, biaya_sks = ? WHERE id_program_studi = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, program.getProgramCode());
            statement.setString(2, program.getName());
            setRequiredInt(statement, 3, program.getFacultyId());
            statement.setInt(4, program.getCostPerCredit());
            statement.setInt(5, program.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Program_Studi WHERE id_program_studi = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static void setRequiredInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("A valid faculty is required.");
        }
        statement.setInt(index, value);
    }

    private static Integer nullableInt(ResultSet result, String column) throws SQLException {
        int value = result.getInt(column);
        return result.wasNull() ? null : value;
    }

    private StudyProgram map(ResultSet result) throws SQLException {
        return new StudyProgram(result.getInt("id_program_studi"), result.getString("kode_program_studi"),
                result.getString("program_studi"), nullableInt(result, "id_fakultas"), result.getInt("biaya_sks"));
    }
}
