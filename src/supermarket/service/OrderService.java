package supermarket.service;

import supermarket.model.CartItem;
import supermarket.model.OrderSummary;
import supermarket.model.Product;
import supermarket.repository.DataStore;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public final class OrderService {
    private static final double DISCOUNT_THRESHOLD = 10_000.0;
    private static final double DISCOUNT_RATE = 0.10;
    private final DataStore store;
    private final ProductService products;

    public OrderService(DataStore store, ProductService products) {
        this.store = store;
        this.products = products;
    }

    public double subtotal(List<CartItem> cart) { return cart.stream().mapToDouble(CartItem::getTotal).sum(); }
    public double discount(List<CartItem> cart) { double subtotal = subtotal(cart); return subtotal >= DISCOUNT_THRESHOLD ? subtotal * DISCOUNT_RATE : 0.0; }
    public double total(List<CartItem> cart) { return subtotal(cart) - discount(cart); }

    public OrderSummary complete(String operatorId, List<CartItem> cart) throws IOException {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty.");

        List<Product> before = store.readProducts();
        for (CartItem item : cart) {
            Product current = before.stream().filter(p -> p.isActive() && p.getId().equals(item.getProduct().getId())).findFirst().orElse(null);
            if (current == null) throw new IllegalArgumentException("Product " + item.getProduct().getName() + " is no longer available.");
            if (Double.compare(current.getPrice(), item.getProduct().getPrice()) != 0) {
                throw new IllegalArgumentException("The price of " + current.getName() + " changed to " + UiMoney(current.getPrice()) + ". Refresh the cart before checkout.");
            }
            if (current.getQuantity() < item.getQuantity()) throw new IllegalArgumentException("Not enough stock for " + current.getName() + ". Available: " + current.getQuantity());
        }

        List<Product> updated = before.stream().map(Product::copy).toList();
        for (CartItem item : cart) {
            Product current = updated.stream().filter(p -> p.getId().equals(item.getProduct().getId())).findFirst().orElseThrow();
            current.setQuantity(current.getQuantity() - item.getQuantity());
        }

        double subtotal = subtotal(cart);
        double discount = subtotal >= DISCOUNT_THRESHOLD ? subtotal * DISCOUNT_RATE : 0.0;
        double total = subtotal - discount;
        OrderSummary order = new OrderSummary("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), LocalDateTime.now(), operatorId, subtotal, discount, total,
                cart.stream().mapToInt(CartItem::getQuantity).sum());

        java.nio.file.Path receipt = null;
        try {
            receipt = writeReceipt(order, cart);
            store.writeProducts(updated);
            store.appendOrder(order);
            return order;
        } catch (IOException ex) {
            try { store.writeProducts(before); } catch (IOException ignored) { }
            if (receipt != null) java.nio.file.Files.deleteIfExists(receipt);
            throw ex;
        }
    }

    private static String UiMoney(double value) { return String.format("%,.2f EGP", value); }

    private java.nio.file.Path writeReceipt(OrderSummary order, List<CartItem> cart) throws IOException {
        var dir = store.getDataDir().resolve("receipts");
        java.nio.file.Files.createDirectories(dir);
        var file = dir.resolve(order.getId() + ".txt");
        try (var writer = java.nio.file.Files.newBufferedWriter(file, java.nio.charset.StandardCharsets.UTF_8)) {
            writer.write("HYPERMARKET\n");
            writer.write("========================================\n");
            writer.write("Order: " + order.getId() + "\n");
            writer.write("Date : " + order.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n");
            writer.write("Seller: " + order.getOperatorId() + "\n");
            writer.write("----------------------------------------\n");
            for (CartItem item : cart) {
                writer.write(String.format("%-20s x%-3d %10.2f%n", item.getProduct().getName(), item.getQuantity(), item.getTotal()));
            }
            writer.write("----------------------------------------\n");
            writer.write(String.format("Subtotal : %10.2f%n", order.getSubtotal()));
            writer.write(String.format("Discount : %10.2f%n", order.getDiscount()));
            writer.write(String.format("TOTAL    : %10.2f%n", order.getTotal()));
            writer.write("========================================\n");
            writer.write("Thank you for shopping with us.\n");
        }
        return file;
    }
}
