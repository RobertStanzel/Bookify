package ro.bookify.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ServiceTest {
    @Test public void testConstructorValid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        assertEquals(1, service.getId());
    }
    
    @Test public void testConstructorNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, null, 30, 50.0));
    }
    
    @Test public void testConstructorEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "", 30, 50.0));
    }
    
    @Test public void testConstructorZeroDuration() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", 0, 50.0));
    }
    
    @Test public void testConstructorNegativeDuration() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", -10, 50.0));
    }
    
    @Test public void testConstructorExcessiveDuration() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", 601, 50.0));
    }
    
    @Test public void testConstructorZeroPrice() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", 30, 0));
    }
    
    @Test public void testConstructorNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", 30, -10.0));
    }
    
    @Test public void testConstructorExcessivePrice() {
        assertThrows(IllegalArgumentException.class, () -> new Service(1, "Haircut", 30, 10001));
    }
    
    @Test public void testSetNameValid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        service.setName("Premium Haircut");
        assertEquals("Premium Haircut", service.getName());
    }
    
    @Test public void testSetNameInvalid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        assertThrows(IllegalArgumentException.class, () -> service.setName(""));
    }
    
    @Test public void testSetDurationValid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        service.setDurationMinutes(45);
        assertEquals(45, service.getDurationMinutes());
    }
    
    @Test public void testSetDurationInvalid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        assertThrows(IllegalArgumentException.class, () -> service.setDurationMinutes(0));
    }
    
    @Test public void testSetPriceValid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        service.setPrice(75.0);
        assertEquals(75.0, service.getPrice());
    }
    
    @Test public void testSetPriceInvalid() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        assertThrows(IllegalArgumentException.class, () -> service.setPrice(-10.0));
    }
    
    @Test public void testToString() {
        Service service = new Service(1, "Haircut", 30, 50.0);
        assertTrue(service.toString().contains("Haircut"));
    }
}
