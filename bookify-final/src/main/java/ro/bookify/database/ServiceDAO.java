package ro.bookify.database;

import ro.bookify.model.Service;
import java.sql.*;
import java.util.*;

public class ServiceDAO {
    public long insert(Service service) throws SQLException {
        String sql = "INSERT INTO services (name, duration_minutes, price) VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getName());
            pstmt.setInt(2, service.getDurationMinutes());
            pstmt.setDouble(3, service.getPrice());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getLong(1);
            throw new SQLException("Failed to insert service");
        }
    }

    public Optional<Service> findById(long id) throws SQLException {
        String sql = "SELECT * FROM services WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSetToService(rs));
            return Optional.empty();
        }
    }

    public List<Service> findAll() throws SQLException {
        String sql = "SELECT * FROM services ORDER BY id";
        List<Service> services = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) services.add(mapResultSetToService(rs));
        }
        return services;
    }

    public void update(Service service) throws SQLException {
        String sql = "UPDATE services SET name = ?, duration_minutes = ?, price = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, service.getName());
            pstmt.setInt(2, service.getDurationMinutes());
            pstmt.setDouble(3, service.getPrice());
            pstmt.setLong(4, service.getId());
            pstmt.executeUpdate();
        }
    }

    private Service mapResultSetToService(ResultSet rs) throws SQLException {
        return new Service(rs.getLong("id"), rs.getString("name"), rs.getInt("duration_minutes"), rs.getDouble("price"));
    }
}
