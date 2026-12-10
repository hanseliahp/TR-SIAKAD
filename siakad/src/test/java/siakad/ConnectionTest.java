package siakad;

import java.sql.SQLException;
import siakad.db.DatabaseConnection;

public final class ConnectionTest {
    private ConnectionTest() { }

    public static void main(String[] args) throws SQLException {
        DatabaseConnection.testConnection();
        System.out.println("Database connection successful.");
    }
}
