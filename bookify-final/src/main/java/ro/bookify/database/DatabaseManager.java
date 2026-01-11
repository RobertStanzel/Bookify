package ro.bookify.database;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/bookify";
    private static final String DB_USER = "bookify_admin";
    private static final String DB_PASSWORD = "bookify123";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, email VARCHAR(255) UNIQUE NOT NULL, password_hash VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'STAFF', 'CLIENT')))");
            stmt.execute("CREATE TABLE IF NOT EXISTS services (id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, duration_minutes INT NOT NULL CHECK (duration_minutes > 0), price DECIMAL(10, 2) NOT NULL CHECK (price > 0))");
            stmt.execute("CREATE TABLE IF NOT EXISTS appointments (id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES users(id), service_id BIGINT NOT NULL REFERENCES services(id), date_time TIMESTAMP NOT NULL, status VARCHAR(20) NOT NULL CHECK (status IN ('CREATED', 'CONFIRMED', 'DONE', 'CANCELLED')))");
            System.out.println("Database tables created successfully!");
        }
    }
}
