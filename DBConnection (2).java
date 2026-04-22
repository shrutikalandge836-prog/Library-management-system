package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — central database connection manager.
 *
 * ✅ DB name   : library_system
 * ✅ DB user   : root
 * 🔴 PASSWORD  : Change to YOUR MySQL root password below.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/library_system?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "your_mysql_root_password"; // ← CHANGE THIS

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC Driver not found.\n" +
                "Add mysql-connector-j JAR to VS Code → Referenced Libraries.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
