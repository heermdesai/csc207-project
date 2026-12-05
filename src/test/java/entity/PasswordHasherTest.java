package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashIsNotThePasswordButStillMatchesIt() {
        final String stored = PasswordHasher.hash("password123");

        assertFalse(stored.contains("password123"));
        assertTrue(stored.startsWith("pbkdf2$"));
        assertTrue(PasswordHasher.matches("password123", stored));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        final String stored = PasswordHasher.hash("password123");

        assertFalse(PasswordHasher.matches("password124", stored));
        assertFalse(PasswordHasher.matches("", stored));
        assertFalse(PasswordHasher.matches(null, stored));
    }

    @Test
    void samePasswordGetsDifferentHashEachTime() {
        assertNotEquals(PasswordHasher.hash("password123"), PasswordHasher.hash("password123"));
    }

    @Test
    void plainOrBrokenStoredValuesNeverMatch() {
        assertFalse(PasswordHasher.matches("password123", "password123"));
        assertFalse(PasswordHasher.matches("password123", "pbkdf2$abc$not-base64!$x"));
        assertFalse(PasswordHasher.matches("password123", null));
    }

    @Test
    void factoryHashesNewAccountsAndUserChecksThePassword() {
        final User user = new UserFactory().create("Saky", "saky@mail.com", "password123");

        assertNotEquals("password123", user.getPassword());
        assertTrue(user.checkPassword("password123"));
        assertFalse(user.checkPassword("wrong"));
    }

    @Test
    void restoredAccountIsNotHashedTwice() {
        final User saved = new UserFactory().create("Saky", "saky@mail.com", "password123");
        final User restored = new UserFactory().restore(saved.getName(), saved.getEmail(), saved.getPassword());

        assertTrue(restored.checkPassword("password123"));
    }
}
