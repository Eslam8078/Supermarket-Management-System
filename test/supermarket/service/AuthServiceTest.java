package supermarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import supermarket.model.Admin;
import supermarket.model.Seller;
import supermarket.model.UserRole;
import supermarket.model.UserSession;
import supermarket.repository.DataStore;
import supermarket.repository.PasswordHasher;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private DataStore store;
    private AuthService auth;

    @BeforeEach
    void setUp() throws IOException {
        store = new DataStore(tempDir, tempDir);
        store.initialize();
        auth = new AuthService(store);
        store.writeAdmins(List.of(
                new Admin("admin", "Store Owner", PasswordHasher.hash("admin123".toCharArray()), true),
                new Admin("retired", "Old Owner", PasswordHasher.hash("admin123".toCharArray()), false)
        ));
        store.writeSellers(List.of(
                new Seller("sara", "Sara", PasswordHasher.hash("seller123".toCharArray()), "female", true)
        ));
    }

    @Test
    @DisplayName("an admin with the right password gets a session")
    void authenticatesAdmin() throws IOException {
        Optional<UserSession> session = auth.authenticate(UserRole.ADMIN, "admin", "admin123".toCharArray());

        assertTrue(session.isPresent());
        assertEquals("Store Owner", session.get().getName());
        assertEquals(UserRole.ADMIN, session.get().getRole());
        assertTrue(session.get().isAdmin());
    }

    @Test
    @DisplayName("the wrong password, an unknown id and an inactive account are all refused")
    void refusesBadCredentials() throws IOException {
        assertTrue(auth.authenticate(UserRole.ADMIN, "admin", "wrong".toCharArray()).isEmpty());
        assertTrue(auth.authenticate(UserRole.ADMIN, "nobody", "admin123".toCharArray()).isEmpty());
        assertTrue(auth.authenticate(UserRole.ADMIN, "retired", "admin123".toCharArray()).isEmpty(),
                "a deactivated admin must not be able to sign in");
    }

    @Test
    @DisplayName("a seller signs in as a seller, not as an admin")
    void authenticatesSeller() throws IOException {
        Optional<UserSession> session = auth.authenticate(UserRole.SELLER, "sara", "seller123".toCharArray());

        assertTrue(session.isPresent());
        assertEquals(UserRole.SELLER, session.get().getRole());
        assertFalse(session.get().isAdmin());
        assertEquals("female", session.get().getGender());
    }

    @Test
    @DisplayName("a seller cannot sign in through the admin door and the other way round")
    void rolesAreNotInterchangeable() throws IOException {
        assertTrue(auth.authenticate(UserRole.ADMIN, "sara", "seller123".toCharArray()).isEmpty());
        assertTrue(auth.authenticate(UserRole.SELLER, "admin", "admin123".toCharArray()).isEmpty());
    }

    @Test
    @DisplayName("updating a seller without a new password keeps the old one working")
    void updateWithoutPasswordKeepsHash() throws IOException {
        auth.updateSellerCredentials("sara", "Sara Ahmed", "female", new char[0]);

        assertEquals("Sara Ahmed", store.readSellers().get(0).getName());
        assertTrue(auth.authenticate(UserRole.SELLER, "sara", "seller123".toCharArray()).isPresent());
    }

    @Test
    @DisplayName("a new password replaces the old hash and the old password stops working")
    void updateWithPasswordReplacesHash() throws IOException {
        auth.updateSellerCredentials("sara", "Sara Ahmed", "female", "brand-new-pass".toCharArray());

        assertTrue(auth.authenticate(UserRole.SELLER, "sara", "brand-new-pass".toCharArray()).isPresent());
        assertTrue(auth.authenticate(UserRole.SELLER, "sara", "seller123".toCharArray()).isEmpty());
    }

    @Test
    @DisplayName("updating a seller that does not exist is an error")
    void updateUnknownSellerFails() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> auth.updateSellerCredentials("ghost", "Ghost", "male", new char[0]));
        assertTrue(error.getMessage().contains("not found"));
    }
}
