package supermarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import supermarket.model.Product;
import supermarket.repository.DataStore;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    @TempDir
    Path tempDir;

    private DataStore store;
    private ProductService service;

    @BeforeEach
    void setUp() throws IOException {
        store = new DataStore(tempDir, tempDir);
        store.initialize();
        service = new ProductService(store);
    }

    @Test
    @DisplayName("a new product is written to the store and comes back")
    void addsProduct() throws IOException {
        service.add("P1", "  Rice 1kg  ", 40.0, 12, LocalDate.of(2027, 1, 31), "6 months");

        List<Product> all = service.getAllProducts();
        assertEquals(1, all.size());
        Product saved = all.get(0);
        assertEquals("P1", saved.getId());
        assertEquals("Rice 1kg", saved.getName(), "names are trimmed before they are stored");
        assertEquals(40.0, saved.getPrice(), 0.001);
        assertEquals(12, saved.getQuantity());
        assertTrue(saved.isActive(), "a new product starts active");
    }

    @Test
    @DisplayName("the same id cannot be used twice, whatever the casing")
    void rejectsDuplicateId() throws IOException {
        service.add("P1", "Rice 1kg", 40.0, 1, null, "6 months");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.add("p1", "Other rice", 50.0, 1, null, "6 months"));

        assertTrue(error.getMessage().contains("already exists"));
        assertEquals(1, service.getAllProducts().size());
    }

    @Test
    @DisplayName("invalid product input is refused before anything is written")
    void rejectsInvalidInput() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> service.add("", "Rice", 10.0, 1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", " ", 10.0, 1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", "Rice", 0.0, 1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", "Rice", -5.0, 1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", "Rice", Double.NaN, 1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", "Rice", 10.0, -1, null, "6 months"));
        assertThrows(IllegalArgumentException.class, () -> service.add("P1", "Rice", 10.0, 1, null, "  "));

        assertTrue(service.getAllProducts().isEmpty());
    }

    @Test
    @DisplayName("updating changes the fields the admin edited and keeps the id")
    void updatesProduct() throws IOException {
        service.add("P1", "Rice 1kg", 40.0, 5, LocalDate.of(2027, 1, 31), "6 months");

        service.update("P1", "Rice 2kg", 70.0, 8, LocalDate.of(2027, 6, 30), "12 months");

        Product updated = service.findActive("P1");
        assertNotNull(updated);
        assertEquals("P1", updated.getId());
        assertEquals("Rice 2kg", updated.getName());
        assertEquals(70.0, updated.getPrice(), 0.001);
        assertEquals(8, updated.getQuantity());
        assertEquals("12 months", updated.getValidityPeriod());
        assertEquals(LocalDate.of(2027, 6, 30), updated.getExpiryDate());
    }

    @Test
    @DisplayName("updating a product that does not exist is an error, not a silent insert")
    void rejectsUpdateOfUnknownProduct() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.update("NOPE", "Ghost", 10.0, 1, null, "6 months"));
        assertTrue(error.getMessage().contains("not found"));
    }

    @Test
    @DisplayName("a deactivated product disappears from the active list but is kept on file")
    void deactivationHidesProductFromActiveList() throws IOException {
        service.add("P1", "Rice 1kg", 40.0, 5, null, "6 months");
        service.add("P2", "Coffee 250g", 180.0, 5, null, "12 months");

        service.setActive("P1", false);

        assertEquals(1, service.getProducts(true).size());
        assertEquals("Coffee 250g", service.getProducts(true).get(0).getName());
        assertEquals(2, service.getAllProducts().size());
        assertNull(service.findActive("P1"));
    }

    @Test
    @DisplayName("decrementing stock lowers the shelf count")
    void decrementsStock() throws IOException {
        service.add("P1", "Rice 1kg", 40.0, 5, null, "6 months");

        service.decrementStock("P1", 2);

        assertEquals(3, service.findActive("P1").getQuantity());
    }

    @Test
    @DisplayName("stock cannot go below zero or below what is asked for")
    void refusesToOverdrawStock() throws IOException {
        service.add("P1", "Rice 1kg", 40.0, 2, null, "6 months");

        assertThrows(IllegalArgumentException.class, () -> service.decrementStock("P1", 3));
        assertThrows(IllegalArgumentException.class, () -> service.decrementStock("P1", 0));
        assertThrows(IllegalArgumentException.class, () -> service.decrementStock("P1", -1));
        assertThrows(IllegalArgumentException.class, () -> service.decrementStock("NOPE", 1));

        assertEquals(2, service.findActive("P1").getQuantity());
    }
}
