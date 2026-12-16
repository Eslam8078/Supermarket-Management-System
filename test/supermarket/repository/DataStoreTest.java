package supermarket.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import supermarket.model.OrderSummary;
import supermarket.model.Product;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataStoreTest {

    @TempDir
    Path tempDir;

    private DataStore store;

    @BeforeEach
    void setUp() throws IOException {
        store = new DataStore(tempDir, tempDir);
        store.initialize();
    }

    @Test
    @DisplayName("initialize creates the four data files")
    void initializeCreatesFiles() {
        for (String name : List.of("products.csv", "sellers.csv", "admins.csv", "orders.csv")) {
            assertTrue(Files.exists(tempDir.resolve(name)), name + " should exist after initialize");
        }
    }

    @Test
    @DisplayName("products survive a write and read round trip, field for field")
    void productRoundTrip() throws IOException {
        LocalDate expiry = LocalDate.of(2027, 3, 15);
        store.writeProducts(List.of(new Product("P1", "Rice 1kg", 40.5, 12, expiry, "6 months", true)));

        List<Product> read = store.readProducts();
        assertEquals(1, read.size());
        Product p = read.get(0);
        assertEquals("P1", p.getId());
        assertEquals("Rice 1kg", p.getName());
        assertEquals(40.5, p.getPrice(), 0.001);
        assertEquals(12, p.getQuantity());
        assertEquals(expiry, p.getExpiryDate());
        assertEquals("6 months", p.getValidityPeriod());
        assertTrue(p.isActive());
    }

    @Test
    @DisplayName("a name with a comma or a quote does not break the file")
    void csvHostileNamesSurvive() throws IOException {
        store.writeProducts(List.of(
                new Product("P1", "Rice, basmati \"premium\"", 40.0, 1, null, "6 months", true),
                new Product("P2", "Coffee 250g", 180.0, 1, null, "12 months", true)
        ));

        List<Product> read = store.readProducts();
        assertEquals(2, read.size());
        assertEquals("Rice, basmati \"premium\"", read.stream().filter(p -> p.getId().equals("P1")).findFirst().orElseThrow().getName());
        assertEquals("Coffee 250g", read.stream().filter(p -> p.getId().equals("P2")).findFirst().orElseThrow().getName());
    }

    @Test
    @DisplayName("products come back sorted by name so the table is stable")
    void productsAreSortedByName() throws IOException {
        store.writeProducts(List.of(
                new Product("P2", "Zucchini", 10.0, 1, null, "1 week", true),
                new Product("P1", "Apples", 10.0, 1, null, "1 week", true)
        ));

        assertEquals(List.of("Apples", "Zucchini"), store.readProducts().stream().map(Product::getName).toList());
    }

    @Test
    @DisplayName("reading before anything was written returns an empty list, not a crash")
    void readingEmptyStoreIsSafe() throws IOException {
        assertTrue(store.readProducts().isEmpty());
        assertTrue(store.readSellers().isEmpty());
        assertTrue(store.readAdmins().isEmpty());
        assertTrue(store.readOrders().isEmpty());
    }

    @Test
    @DisplayName("orders are appended and come back newest first")
    void ordersAppendAndSort() throws IOException {
        LocalDateTime now = LocalDateTime.now();
        store.appendOrder(new OrderSummary("ORD-1", now.minusHours(2), "sara", 100, 0, 100, 2));
        store.appendOrder(new OrderSummary("ORD-2", now, "sara", 200, 20, 180, 3));

        List<OrderSummary> orders = store.readOrders();
        assertEquals(2, orders.size());
        assertEquals("ORD-2", orders.get(0).getId());
        assertEquals(180.0, orders.get(0).getTotal(), 0.001);
        assertEquals("ORD-1", orders.get(1).getId());
    }

    @Test
    @DisplayName("a write leaves no temporary file behind")
    void writeLeavesNoTempFile() throws IOException {
        store.writeProducts(List.of(new Product("P1", "Rice", 10.0, 1, null, "6 months", true)));

        try (var files = Files.list(tempDir)) {
            assertTrue(files.noneMatch(p -> p.getFileName().toString().endsWith(".tmp")));
        }
    }

    @Test
    @DisplayName("a legacy text file is migrated into the new format once")
    void migratesLegacyProducts() throws IOException {
        Path legacyDir = Files.createDirectories(tempDir.resolve("legacy"));
        Files.writeString(legacyDir.resolve("PRODUCTS.txt"),
                "P9 LegacyItem 25.5 7 2027-01-01 6months\n",
                StandardCharsets.UTF_8);

        DataStore migrating = new DataStore(Files.createDirectories(tempDir.resolve("data")), legacyDir);
        migrating.initialize();

        List<Product> migrated = migrating.readProducts();
        assertEquals(1, migrated.size());
        assertEquals("P9", migrated.get(0).getId());
        assertEquals(25.5, migrated.get(0).getPrice(), 0.001);
        assertEquals(7, migrated.get(0).getQuantity());
    }

    @Test
    @DisplayName("an existing data file is never overwritten by the migration")
    void migrationDoesNotClobberExistingData() throws IOException {
        Path legacyDir = Files.createDirectories(tempDir.resolve("legacy2"));
        Files.writeString(legacyDir.resolve("PRODUCTS.txt"), "P9 Legacy 1.0 1 2027-01-01 1month\n");

        store.writeProducts(List.of(new Product("P1", "Rice", 10.0, 1, null, "6 months", true)));
        DataStore again = new DataStore(tempDir, legacyDir);
        again.initialize();

        assertEquals(List.of("Rice"), again.readProducts().stream().map(Product::getName).toList());
    }
}
