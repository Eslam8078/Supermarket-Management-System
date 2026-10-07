package supermarket.service;

import supermarket.model.Product;
import supermarket.repository.DataStore;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public final class ProductService {
    private final DataStore store;

    public ProductService(DataStore store) { this.store = store; }

    public List<Product> getProducts(boolean activeOnly) throws IOException {
        return store.readProducts().stream().filter(p -> !activeOnly || p.isActive()).toList();
    }

    public List<Product> getAllProducts() throws IOException { return store.readProducts(); }

    public void add(String id, String name, double price, int quantity, LocalDate expiryDate, String validity) throws IOException {
        validate(id, name, price, quantity, validity);
        var products = store.readProducts();
        if (products.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id.trim()))) throw new IllegalArgumentException("Product ID already exists.");
        products.add(new Product(id.trim(), name.trim(), price, quantity, expiryDate, validity.trim(), true));
        store.writeProducts(products);
    }

    public void update(String originalId, String name, double price, int quantity, LocalDate expiryDate, String validity) throws IOException {
        validate(originalId, name, price, quantity, validity);
        var products = store.readProducts();
        Product product = products.stream().filter(p -> p.getId().equalsIgnoreCase(originalId.trim())).findFirst().orElseThrow(() -> new IllegalArgumentException("Product not found."));
        product.setName(name.trim());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setExpiryDate(expiryDate);
        product.setValidityPeriod(validity.trim());
        store.writeProducts(products);
    }

    public void setActive(String id, boolean active) throws IOException {
        var products = store.readProducts();
        Product product = products.stream().filter(p -> p.getId().equalsIgnoreCase(id.trim())).findFirst().orElseThrow(() -> new IllegalArgumentException("Product not found."));
        product.setActive(active);
        store.writeProducts(products);
    }

    public Product findActive(String id) throws IOException {
        return store.readProducts().stream().filter(p -> p.isActive() && p.getId().equalsIgnoreCase(id.trim())).findFirst().orElse(null);
    }

    public void decrementStock(String id, int quantity) throws IOException {
        var products = store.readProducts();
        Product product = products.stream().filter(p -> p.isActive() && p.getId().equals(id)).findFirst().orElseThrow(() -> new IllegalArgumentException("Product not found."));
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        if (product.getQuantity() < quantity) throw new IllegalArgumentException("Insufficient stock for " + product.getName() + ".");
        product.setQuantity(product.getQuantity() - quantity);
        store.writeProducts(products);
    }

    private void validate(String id, String name, double price, int quantity, String validity) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Product ID is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name is required.");
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Price must be greater than zero.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        if (validity == null || validity.isBlank()) throw new IllegalArgumentException("Validity period is required.");
    }
}
