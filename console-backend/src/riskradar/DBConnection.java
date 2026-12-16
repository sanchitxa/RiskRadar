package riskradar;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC connection helper.
 *
 * Edit the three defaults below, or set the environment variables
 * RR_DB_URL, RR_DB_USER and RR_DB_PASS so the password never sits in the code.
 */
public final class DBConnection {

    private static final String URL  = env("RR_DB_URL",
            "jdbc:mysql://localhost:3306/backlog_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = env("RR_DB_USER", "root");
    private static final String PASS = envAllowEmpty("RR_DB_PASS", "your_password");

    private DBConnection() { }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    /** Like env(), but an empty value is respected (MySQL installs with an empty root password). */
    private static String envAllowEmpty(String key, String fallback) {
        String v = System.getenv(key);
        return v == null ? fallback : v;
    }

    /** Opens a new connection. Callers close it with try-with-resources. */
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
