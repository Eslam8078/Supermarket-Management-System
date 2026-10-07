package supermarket.service;

import supermarket.model.Seller;
import supermarket.repository.DataStore;
import supermarket.repository.PasswordHasher;

import java.io.IOException;
import java.util.List;

public final class SellerService {
    private final DataStore store;
    public SellerService(DataStore store) { this.store = store; }

    public List<Seller> getSellers() throws IOException { return store.readSellers(); }

    public void add(String id, String name, String gender, char[] password) throws IOException {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Seller ID is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Seller name is required.");
        if (password.length < 4) throw new IllegalArgumentException("Password must contain at least 4 characters.");
        if (gender == null || gender.isBlank()) throw new IllegalArgumentException("Gender is required.");
        List<Seller> sellers = store.readSellers();
        if (sellers.stream().anyMatch(s -> s.getId().equalsIgnoreCase(id.trim()))) throw new IllegalArgumentException("Seller ID already exists.");
        sellers.add(new Seller(id.trim(), name.trim(), PasswordHasher.hash(password), gender.trim(), true));
        store.writeSellers(sellers);
    }

    public void update(String id, String name, String gender, char[] password) throws IOException {
        List<Seller> sellers = store.readSellers();
        Seller seller = sellers.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Seller not found."));
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Seller name is required.");
        if (gender == null || gender.isBlank()) throw new IllegalArgumentException("Gender is required.");
        seller.setName(name.trim());
        seller.setGender(gender.trim());
        if (password.length > 0) {
            if (password.length < 4) throw new IllegalArgumentException("Password must contain at least 4 characters.");
            seller.setPasswordHash(PasswordHasher.hash(password));
        }
        store.writeSellers(sellers);
    }

    public void setActive(String id, boolean active) throws IOException {
        List<Seller> sellers = store.readSellers();
        Seller seller = sellers.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Seller not found."));
        seller.setActive(active);
        store.writeSellers(sellers);
    }
}
