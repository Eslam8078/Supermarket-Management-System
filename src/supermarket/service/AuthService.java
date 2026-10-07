package supermarket.service;

import supermarket.model.Admin;
import supermarket.model.Seller;
import supermarket.model.UserRole;
import supermarket.model.UserSession;
import supermarket.repository.DataStore;
import supermarket.repository.PasswordHasher;

import java.io.IOException;
import java.util.Optional;

public final class AuthService {
    private final DataStore store;

    public AuthService(DataStore store) { this.store = store; }

    public Optional<UserSession> authenticate(UserRole role, String id, char[] password) throws IOException {
        if (role == UserRole.ADMIN) {
            for (Admin admin : store.readAdmins()) {
                if (admin.isActive() && admin.getId().equals(id) && PasswordHasher.verify(password, admin.getPasswordHash())) {
                    return Optional.of(new UserSession(admin.getId(), admin.getName(), UserRole.ADMIN, ""));
                }
            }
        } else {
            for (Seller seller : store.readSellers()) {
                if (seller.isActive() && seller.getId().equals(id) && PasswordHasher.verify(password, seller.getPasswordHash())) {
                    return Optional.of(new UserSession(seller.getId(), seller.getName(), UserRole.SELLER, seller.getGender()));
                }
            }
        }
        return Optional.empty();
    }

    public void updateSellerCredentials(String id, String name, String gender, char[] password) throws IOException {
        var sellers = store.readSellers();
        Seller seller = sellers.stream().filter(s -> s.getId().equals(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Seller not found."));
        seller.setName(name.trim());
        seller.setGender(gender.trim());
        if (password.length > 0) seller.setPasswordHash(PasswordHasher.hash(password));
        store.writeSellers(sellers);
    }
}
