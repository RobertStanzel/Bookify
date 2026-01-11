package ro.bookify.model;

import java.time.LocalDateTime;

public class Appointment {
    private long id;
    private long userId;
    private long serviceId;
    private LocalDateTime dateTime;
    private String status;

    public Appointment(long id, long userId, long serviceId, LocalDateTime dateTime, String status) {
        validateInputs(userId, serviceId, dateTime, status);
        this.id = id;
        this.userId = userId;
        this.serviceId = serviceId;
        this.dateTime = dateTime;
        this.status = status;
    }

    private void validateInputs(long userId, long serviceId, LocalDateTime dateTime, String status) {
        if (userId <= 0) throw new IllegalArgumentException("User ID must be positive");
        if (serviceId <= 0) throw new IllegalArgumentException("Service ID must be positive");
        if (dateTime == null) throw new IllegalArgumentException("DateTime cannot be null");
        if (dateTime.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("Cannot create appointment in the past");
        if (status == null || !isValidStatus(status)) throw new IllegalArgumentException("Invalid status");
    }

    private boolean isValidStatus(String status) {
        return status.equals("CREATED") || status.equals("CONFIRMED") || status.equals("DONE") || status.equals("CANCELLED");
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public long getServiceId() { return serviceId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        if (status == null || !isValidStatus(status)) throw new IllegalArgumentException("Invalid status");
        this.status = status;
    }

    public void setDateTime(LocalDateTime dateTime) {
        if (dateTime == null) throw new IllegalArgumentException("DateTime cannot be null");
        this.dateTime = dateTime;
    }

    @Override
    public String toString() {
        return "[" + id + "] user=" + userId + ", service=" + serviceId + ", at=" + dateTime + ", status=" + status;
    }
}
