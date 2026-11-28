package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Connects to local MySQL and ensures the Resolve360 schema exists. */
public final class Database {
    private static final String HOST = setting("RESOLVE360_DB_HOST", "127.0.0.1");
    private static final String PORT = setting("RESOLVE360_DB_PORT", "3306");
    private static final String NAME = setting("RESOLVE360_DB_NAME", "resolve360");
    private static final String USER = setting("RESOLVE360_DB_USER", "root");
    private static final String PASSWORD = setting("RESOLVE360_DB_PASSWORD", "root");
    private static boolean initialized;

    private Database() { }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static void validateDatabaseName() {
        if (!NAME.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("RESOLVE360_DB_NAME may contain only letters, numbers, and underscores");
        }
    }

    private static String serverUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    }

    private static String databaseUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME
            + "?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    }

    public static Connection getConnection() throws SQLException {
        if (!initialized) initializeSchema();
        return DriverManager.getConnection(databaseUrl(), USER, PASSWORD);
    }

    private static void initializeSchema() throws SQLException {
        validateDatabaseName();
        try (Connection connection = DriverManager.getConnection(serverUrl(), USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + NAME + "` CHARACTER SET utf8mb4");
        }

        try (Connection connection = DriverManager.getConnection(databaseUrl(), USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                + "user_id INT PRIMARY KEY, name VARCHAR(150) NOT NULL, "
                + "email VARCHAR(254) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL, "
                + "role VARCHAR(20) NOT NULL) ENGINE=InnoDB");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS complaints ("
                + "complaint_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "student_id INT NOT NULL, category VARCHAR(32) NOT NULL, "
                + "subcategory VARCHAR(64) NOT NULL, status VARCHAR(32) NOT NULL, "
                + "description TEXT NOT NULL, authority_id INT NOT NULL DEFAULT -1, "
                + "assigned_department VARCHAR(32), "
                + "CONSTRAINT fk_complaint_student FOREIGN KEY (student_id) REFERENCES users(user_id)) "
                + "ENGINE=InnoDB AUTO_INCREMENT=1001");
            initialized = true;
        }
    }
}
