package cinema.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 * University of Bedfordshire – Cinema Seat Booking System
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/cinema_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "radhe@030303";          // ← change to your MySQL root password

    private static Connection instance;

    private DatabaseConnection() {}

    /** Returns the shared connection, (re)creating it if closed or null. */
    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC driver not found. Add mysql-connector-j to classpath.", e);
            }
            instance = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return instance;
    }

    /** Closes the shared connection if it is open. */
    public static void close() {
        if (instance != null) {
            try { instance.close(); } catch (SQLException ignored) {}
            instance = null;
        }
    }
}
