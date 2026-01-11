package ro.bookify.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {
    @Test public void testConstructorValid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertEquals(1, user.getId());
    }
    
    @Test public void testConstructorNullName() {
        assertThrows(IllegalArgumentException.class, () -> new User(1, null, "john@example.com", "password123", Role.CLIENT));
    }
    
    @Test public void testConstructorEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new User(1, "", "john@example.com", "password123", Role.CLIENT));
    }
    
    @Test public void testConstructorInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> new User(1, "John", "invalid", "password123", Role.CLIENT));
    }
    
    @Test public void testConstructorShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> new User(1, "John", "john@example.com", "12345", Role.CLIENT));
    }
    
    @Test public void testConstructorNullRole() {
        assertThrows(IllegalArgumentException.class, () -> new User(1, "John", "john@example.com", "password123", null));
    }
    
    @Test public void testPasswordHashing() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertNotEquals("password123", user.getPasswordHash());
    }
    
    @Test public void testPasswordVerificationSuccess() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertTrue(user.checkPassword("password123"));
    }
    
    @Test public void testPasswordVerificationFailure() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertFalse(user.checkPassword("wrongpass"));
    }
    
    @Test public void testSetNameValid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        user.setName("Jane");
        assertEquals("Jane", user.getName());
    }
    
    @Test public void testSetNameInvalid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertThrows(IllegalArgumentException.class, () -> user.setName(""));
    }
    
    @Test public void testSetEmailValid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
    }
    
    @Test public void testSetEmailInvalid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertThrows(IllegalArgumentException.class, () -> user.setEmail("invalid"));
    }
    
    @Test public void testSetRoleValid() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        user.setRole(Role.ADMIN);
        assertEquals(Role.ADMIN, user.getRole());
    }
    
    @Test public void testSetRoleNull() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertThrows(IllegalArgumentException.class, () -> user.setRole(null));
    }
    
    @Test public void testSetPassword() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        String oldHash = user.getPasswordHash();
        user.setPassword("newpassword123");
        assertNotEquals(oldHash, user.getPasswordHash());
    }
    
    @Test public void testToString() {
        User user = new User(1, "John", "john@example.com", "password123", Role.CLIENT);
        assertTrue(user.toString().contains("John"));
    }
}
