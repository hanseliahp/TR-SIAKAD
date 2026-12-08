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
    private static final String COLUMNS = "id_periode_akademik, tahun_ajar, semester, status_aktif";

    public boolean insert(AcademicPeriod period) throws SQLException {
        if (period.isActive()) {
            return inTransaction(connection -> {
                insert(connection, period);
                activate(connection, period.getId());
                return true;
            });
        }
        String sql = "INSERT INTO Periode_Akademik (" + COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, period, false);
            return statement.executeUpdate() == 1;
        }
    }

    public List<AcademicPeriod> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Periode_Akademik ORDER BY id_periode_akademik";
        List<AcademicPeriod> periods = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) periods.add(map(result));
        }
        return periods;
    }

    public Optional<AcademicPeriod> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Periode_Akademik WHERE id_periode_akademik = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<AcademicPeriod> search(String keyword) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Periode_Akademik "
                + "WHERE tahun_ajar LIKE ? OR semester LIKE ? ORDER BY id_periode_akademik";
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
        if (period.isActive()) {
            return inTransaction(connection -> {
                lockPeriods(connection);
                String sql = "UPDATE Periode_Akademik SET tahun_ajar = ?, semester = ? WHERE id_periode_akademik = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, period.getAcademicYear());
                    statement.setString(2, period.getSemester());
                    statement.setInt(3, period.getId());
                    if (statement.executeUpdate() == 0 && findById(connection, period.getId()).isEmpty()) {
                        throw new SQLException("Academic period not found: " + period.getId());
                    }
                }
                activateLocked(connection, period.getId());
                return true;
            });
        }
        String sql = "UPDATE Periode_Akademik SET tahun_ajar = ?, semester = ?, status_aktif = FALSE "
                + "WHERE id_periode_akademik = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, period.getAcademicYear());
            statement.setString(2, period.getSemester());
            statement.setInt(3, period.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean setActive(int id) throws SQLException {
        return inTransaction(connection -> {
            activate(connection, id);
            return true;
        });
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Periode_Akademik WHERE id_periode_akademik = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private void insert(Connection connection, AcademicPeriod period) throws SQLException {
        String sql = "INSERT INTO Periode_Akademik (" + COLUMNS + ") VALUES (?, ?, ?, FALSE)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, period.getId());
            statement.setString(2, period.getAcademicYear());
            statement.setString(3, period.getSemester());
            statement.executeUpdate();
        }
    }

    private static void bind(PreparedStatement statement, AcademicPeriod period, boolean active) throws SQLException {
        statement.setInt(1, period.getId());
        statement.setString(2, period.getAcademicYear());
        statement.setString(3, period.getSemester());
        statement.setBoolean(4, active);
    }

    private static void activate(Connection connection, int id) throws SQLException {
        lockPeriods(connection);
        activateLocked(connection, id);
    }

    private static void lockPeriods(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id_periode_akademik FROM Periode_Akademik FOR UPDATE");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                result.getInt(1);
            }
        }
    }

    private static void activateLocked(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Periode_Akademik SET status_aktif = FALSE WHERE status_aktif = TRUE")) {
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Periode_Akademik SET status_aktif = TRUE WHERE id_periode_akademik = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Academic period not found: " + id);
            }
        }
    }

    private static Optional<AcademicPeriod> findById(Connection connection, int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Periode_Akademik WHERE id_periode_akademik = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    private static <T> T inTransaction(TransactionWork<T> work) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            Throwable failure = null;
            try {
                connection.setAutoCommit(false);
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException exception) {
                failure = exception;
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    exception.addSuppressed(rollbackFailure);
                }
                throw exception;
            } finally {
                try {
                    connection.setAutoCommit(autoCommit);
                } catch (SQLException restoreFailure) {
                    if (failure != null) failure.addSuppressed(restoreFailure);
                    else throw restoreFailure;
                }
            }
        }
    }

    private static AcademicPeriod map(ResultSet result) throws SQLException {
        return new AcademicPeriod(result.getInt("id_periode_akademik"), result.getString("tahun_ajar"),
                result.getString("semester"), result.getBoolean("status_aktif"));
    }

    @FunctionalInterface
    private interface TransactionWork<T> {
        T execute(Connection connection) throws SQLException;
    }
}
