package siakad;

import java.sql.Connection;
import java.sql.SQLException;
import siakad.db.DatabaseConnection;

public final class ConnectionTest {
    private ConnectionTest() { }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (!connection.isValid(2)) {
                throw new SQLException("The database connection is not valid.");
            }
            System.out.println("Database connection successful.");
        }
    }
}
