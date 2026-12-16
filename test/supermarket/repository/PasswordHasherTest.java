package supermarket.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    @DisplayName("the stored hash never contains the password itself")
    void hashHidesPassword() {
        String stored = PasswordHasher.hash("admin123".toCharArray());

        assertNotEquals("admin123", stored);
        assertFalse(stored.contains("admin123"));
        assertTrue(stored.startsWith("120000:"), "the iteration count is stored with the hash");
        assertEquals(3, stored.split(":").length);
    }

    @Test
    @DisplayName("the right password verifies and a wrong one does not")
    void verifyChecksPassword() {
        String stored = PasswordHasher.hash("seller123".toCharArray());

        assertTrue(PasswordHasher.verify("seller123".toCharArray(), stored));
        assertFalse(PasswordHasher.verify("seller124".toCharArray(), stored));
        assertFalse(PasswordHasher.verify("".toCharArray(), stored));
    }

    @Test
    @DisplayName("hashing the same password twice gives different hashes")
    void hashesAreSalted() {
        String first = PasswordHasher.hash("same-password".toCharArray());
        String second = PasswordHasher.hash("same-password".toCharArray());

        assertNotEquals(first, second, "each hash must use a fresh salt");
        assertTrue(PasswordHasher.verify("same-password".toCharArray(), first));
        assertTrue(PasswordHasher.verify("same-password".toCharArray(), second));
    }

    @Test
    @DisplayName("a corrupt stored hash is a failed login, not a crash")
    void corruptHashFailsSafely() {
        assertFalse(PasswordHasher.verify("admin123".toCharArray(), "not-a-hash"));
        assertFalse(PasswordHasher.verify("admin123".toCharArray(), ""));
        assertFalse(PasswordHasher.verify("admin123".toCharArray(), "120000:notbase64:alsobad"));
        assertFalse(PasswordHasher.verify("admin123".toCharArray(), null));
    }
}
