package supermarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import supermarket.model.CartItem;
import supermarket.model.OrderSummary;
import supermarket.model.Product;
import supermarket.repository.DataStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    @TempDir
    Path tempDir;

    private DataStore store;
    private ProductService products;
    private OrderService orders;

    @BeforeEach
    void setUp() throws IOException {
        store = new DataStore(tempDir, tempDir);
        store.initialize();
        products = new ProductService(store);
        orders = new OrderService(store, products);
        store.writeProducts(List.of(
                new Product("P1", "Rice 1kg", 40.0, 10, LocalDate.now().plusMonths(6), "6 months", true),
                new Product("P2", "Coffee 250g", 180.0, 3, LocalDate.now().plusMonths(12), "12 months", true)
        ));
    }

    private Product product(String id) throws IOException {
        return store.readProducts().stream().filter(p -> p.getId().equals(id)).findFirst().orElseThrow();
    }

    @Test
    @DisplayName("subtotal, discount and total add up for a small basket")
    void computesTotalsForSmallBasket() throws IOException {
        List<CartItem> cart = List.of(new CartItem(product("P1"), 2), new CartItem(product("P2"), 1));

        assertEquals(260.0, orders.subtotal(cart), 0.001);
        assertEquals(0.0, orders.discount(cart), 0.001);
        assertEquals(260.0, orders.total(cart), 0.001);
    }

    @Test
    @DisplayName("the 10% discount starts exactly at 10,000 and not a piastre before")
    void discountStartsAtTheThreshold() {
        Product cheap = new Product("P1", "Rice 1kg", 9_999.99, 10, null, "6 months", true);
        Product justOver = new Product("P2", "Coffee 250g", 10_000.0, 10, null, "12 months", true);

        List<CartItem> below = List.of(new CartItem(cheap, 1));
        List<CartItem> atThreshold = List.of(new CartItem(justOver, 1));

        assertEquals(0.0, orders.discount(below), 0.001);
        assertEquals(1_000.0, orders.discount(atThreshold), 0.001);
        assertEquals(9_000.0, orders.total(atThreshold), 0.001);
    }

    @Test
    @DisplayName("checkout takes the stock and records the order")
    void completeTakesStockAndRecordsOrder() throws IOException {
        List<CartItem> cart = List.of(new CartItem(product("P1"), 3));

        OrderSummary order = orders.complete("seller-1", cart);

        assertEquals(7, product("P1").getQuantity(), "stock must drop by the quantity sold");
        assertEquals(120.0, order.getSubtotal(), 0.001);
        assertEquals(0.0, order.getDiscount(), 0.001);
        assertEquals(120.0, order.getTotal(), 0.001);
        assertEquals(3, order.getItemCount());
        assertEquals("seller-1", order.getOperatorId());
        assertTrue(order.getId().startsWith("ORD-"));

        List<OrderSummary> saved = store.readOrders();
        assertEquals(1, saved.size());
        assertEquals(order.getId(), saved.get(0).getId());
    }

    @Test
    @DisplayName("checkout writes a receipt that carries the order number and total")
    void completeWritesReceipt() throws IOException {
        OrderSummary order = orders.complete("seller-1", List.of(new CartItem(product("P1"), 3)));

        Path receipt = tempDir.resolve("receipts").resolve(order.getId() + ".txt");
        assertTrue(Files.exists(receipt), "a receipt file must exist for every order");

        String text = Files.readString(receipt);
        assertTrue(text.contains(order.getId()));
        assertTrue(text.contains("TOTAL"));
        assertTrue(text.contains("120.00"));
    }

    @Test
    @DisplayName("an empty cart cannot be checked out")
    void rejectsEmptyCart() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> orders.complete("seller-1", List.of()));
        assertTrue(error.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    @DisplayName("checkout refuses when the shelf does not hold enough")
    void rejectsWhenStockIsTooLow() throws IOException {
        List<CartItem> cart = List.of(new CartItem(product("P2"), 4));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> orders.complete("seller-1", cart));

        assertTrue(error.getMessage().contains("Not enough stock"));
        assertEquals(3, product("P2").getQuantity(), "a rejected checkout must not touch the stock");
        assertEquals(0, store.readOrders().size(), "a rejected checkout must not record an order");
    }

    @Test
    @DisplayName("checkout refuses when the price changed under the cart")
    void rejectsWhenPriceChanged() throws IOException {
        Product stale = product("P1");
        products.update("P1", "Rice 1kg", 45.0, 10, LocalDate.now().plusMonths(6), "6 months");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> orders.complete("seller-1", List.of(new CartItem(stale, 1))));

        assertTrue(error.getMessage().contains("price"));
        assertEquals(10, product("P1").getQuantity(), "stock must not move on a rejected checkout");
    }

    @Test
    @DisplayName("checkout refuses a product that was deactivated")
    void rejectsInactiveProduct() throws IOException {
        Product stale = product("P1");
        products.setActive("P1", false);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> orders.complete("seller-1", List.of(new CartItem(stale, 1))));

        assertTrue(error.getMessage().contains("no longer available"));
    }

    @Test
    @DisplayName("a failed checkout leaves the stock file exactly as it was")
    void failedCheckoutLeavesStockUntouched() throws IOException {
        List<CartItem> cart = List.of(new CartItem(product("P1"), 1), new CartItem(product("P2"), 5));
        int before = product("P1").getQuantity();

        assertThrows(IllegalArgumentException.class, () -> orders.complete("seller-1", cart));

        assertEquals(before, product("P1").getQuantity());
    }
}
