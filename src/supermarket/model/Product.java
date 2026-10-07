package supermarket.model;

import java.time.LocalDate;

public final class Product {
    private String id;
    private String name;
    private double price;
    private int quantity;
    private LocalDate expiryDate;
    private String validityPeriod;
    private boolean active;

    public Product(String id, String name, double price, int quantity, LocalDate expiryDate, String validityPeriod, boolean active) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.validityPeriod = validityPeriod;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getValidityPeriod() { return validityPeriod; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setValidityPeriod(String validityPeriod) { this.validityPeriod = validityPeriod; }
    public void setActive(boolean active) { this.active = active; }

    public Product copy() {
        return new Product(id, name, price, quantity, expiryDate, validityPeriod, active);
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
