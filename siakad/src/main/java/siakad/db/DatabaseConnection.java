
package siakad.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mariadb://localhost:3306/siakad_db";

    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {

        String url = setting(
                "siakad.db.url",
                "SIAKAD_DB_URL",
                DEFAULT_URL
        );

        String user = setting(
                "siakad.db.user",
                "SIAKAD_DB_USER",
                DEFAULT_USER
        );

        String password = setting(
                "siakad.db.password",
                "SIAKAD_DB_PASSWORD",
                DEFAULT_PASSWORD
        );

        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);

        return DriverManager.getConnection(url, properties);
    }

    private static String setting(
            String propertyName,
            String environmentName,
            String defaultValue) {

        String value = System.getProperty(propertyName);

        if (value == null || value.isBlank()) {
            value = System.getenv(environmentName);
        }

        return value == null || value.isBlank()
                ? defaultValue
                : value;
    }
}
