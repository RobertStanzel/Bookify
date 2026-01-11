package ro.bookify.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class AppointmentTest {
    @Test public void testConstructorValid() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        assertEquals(1, apt.getId());
    }
    
    @Test public void testConstructorZeroUserId() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 0, 20, future, "CREATED"));
    }
    
    @Test public void testConstructorNegativeUserId() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, -5, 20, future, "CREATED"));
    }
    
    @Test public void testConstructorZeroServiceId() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 10, 0, future, "CREATED"));
    }
    
    @Test public void testConstructorNullDateTime() {
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 10, 20, null, "CREATED"));
    }
    
    @Test public void testConstructorPastDateTime() {
        LocalDateTime past = LocalDateTime.now().minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 10, 20, past, "CREATED"));
    }
    
    @Test public void testConstructorInvalidStatus() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 10, 20, future, "INVALID"));
    }
    
    @Test public void testConstructorNullStatus() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 10, 20, future, null));
    }
    
    @Test public void testSetStatusValid() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        apt.setStatus("CONFIRMED");
        assertEquals("CONFIRMED", apt.getStatus());
    }
    
    @Test public void testSetStatusInvalid() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        assertThrows(IllegalArgumentException.class, () -> apt.setStatus("INVALID"));
    }
    
    @Test public void testSetDateTimeValid() {
        LocalDateTime future1 = LocalDateTime.now().plusDays(1);
        LocalDateTime future2 = LocalDateTime.now().plusDays(2);
        Appointment apt = new Appointment(1, 10, 20, future1, "CREATED");
        apt.setDateTime(future2);
        assertEquals(future2, apt.getDateTime());
    }
    
    @Test public void testSetDateTimeNull() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        assertThrows(IllegalArgumentException.class, () -> apt.setDateTime(null));
    }
    
    @Test public void testAllValidStatuses() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt1 = new Appointment(1, 10, 20, future, "CREATED");
        assertEquals("CREATED", apt1.getStatus());
        Appointment apt2 = new Appointment(2, 10, 20, future, "CONFIRMED");
        assertEquals("CONFIRMED", apt2.getStatus());
    }
    
    @Test public void testStatusTransitions() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        apt.setStatus("CONFIRMED");
        assertEquals("CONFIRMED", apt.getStatus());
        apt.setStatus("DONE");
        assertEquals("DONE", apt.getStatus());
    }
    
    @Test public void testToString() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment apt = new Appointment(1, 10, 20, future, "CREATED");
        assertTrue(apt.toString().contains("CREATED"));
    }
}
