package restaurant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a new JDBC connection using the application environment. */
public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        String user = System.getenv("WARDAN_DB_USER");
        String password = System.getenv("WARDAN_DB_PASSWORD");
        String url = System.getenv().getOrDefault("WARDAN_DB_URL", "jdbc:mysql://localhost:3306/wardan");
        if (user == null || password == null) {
            throw new SQLException("Set WARDAN_DB_USER and WARDAN_DB_PASSWORD before starting.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
