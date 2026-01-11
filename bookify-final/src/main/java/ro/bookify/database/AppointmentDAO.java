package ro.bookify.database;

import ro.bookify.model.Appointment;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AppointmentDAO {
    public long insert(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO appointments (user_id, service_id, date_time, status) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, appointment.getUserId());
            pstmt.setLong(2, appointment.getServiceId());
            pstmt.setTimestamp(3, Timestamp.valueOf(appointment.getDateTime()));
            pstmt.setString(4, appointment.getStatus());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getLong(1);
            throw new SQLException("Failed to insert appointment");
        }
    }

    public Optional<Appointment> findById(long id) throws SQLException {
        String sql = "SELECT * FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSetToAppointment(rs));
            return Optional.empty();
        }
    }

    public List<Appointment> findAll() throws SQLException {
        String sql = "SELECT * FROM appointments ORDER BY date_time DESC";
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) appointments.add(mapResultSetToAppointment(rs));
        }
        return appointments;
    }

    public List<Appointment> findByUserId(long userId) throws SQLException {
        String sql = "SELECT * FROM appointments WHERE user_id = ? ORDER BY date_time DESC";
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) appointments.add(mapResultSetToAppointment(rs));
        }
        return appointments;
    }

    public boolean hasOverlappingAppointment(long userId, LocalDateTime dateTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND date_time = ? AND status NOT IN ('CANCELLED')";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setTimestamp(2, Timestamp.valueOf(dateTime));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
            return false;
        }
    }

    public void update(Appointment appointment) throws SQLException {
        String sql = "UPDATE appointments SET user_id = ?, service_id = ?, date_time = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, appointment.getUserId());
            pstmt.setLong(2, appointment.getServiceId());
            pstmt.setTimestamp(3, Timestamp.valueOf(appointment.getDateTime()));
            pstmt.setString(4, appointment.getStatus());
            pstmt.setLong(5, appointment.getId());
            pstmt.executeUpdate();
        }
    }

    private Appointment mapResultSetToAppointment(ResultSet rs) throws SQLException {
        return new Appointment(rs.getLong("id"), rs.getLong("user_id"), rs.getLong("service_id"), rs.getTimestamp("date_time").toLocalDateTime(), rs.getString("status"));
    }
}
