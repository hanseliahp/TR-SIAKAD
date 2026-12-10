package siakad.security;

import java.sql.Connection;
import java.sql.SQLException;
import siakad.db.DatabaseConnection;

public abstract class SessionBoundDAO {
    protected final Connection openAdminConnection() throws SQLException {
        SessionContext.requireAdmin();
        return DatabaseConnection.getConnection();
    }

    protected final Connection openUserScopedConnection() throws SQLException {
        return SessionContext.openUserScopedConnection();
    }

    protected final Connection openAuthenticationConnection() throws SQLException {
        SessionContext.requireAuthentication();
        return DatabaseConnection.getConnection();
    }
}
