package supermarket.repository;

import supermarket.model.Admin;
import supermarket.model.OrderSummary;
import supermarket.model.Product;
import supermarket.model.Seller;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DataStore {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String PRODUCTS = "products.csv";
    private static final String SELLERS = "sellers.csv";
    private static final String ADMINS = "admins.csv";
    private static final String ORDERS = "orders.csv";

    private final Path dataDir;
    private final Path legacyDir;

    public DataStore(Path dataDir, Path legacyDir) {
        this.dataDir = dataDir;
        this.legacyDir = legacyDir;
    }

    public synchronized void initialize() throws IOException {
        Files.createDirectories(dataDir);
        migrateProductsIfNeeded();
        migrateSellersIfNeeded();
        migrateAdminsIfNeeded();
        if (!Files.exists(path(ORDERS))) {
            writeLines(path(ORDERS), List.of("id,dateTime,operatorId,subtotal,discount,total,itemCount"));
        }
    }

    public Path getDataDir() { return dataDir; }

    public synchronized List<Product> readProducts() throws IOException {
        Path file = path(PRODUCTS);
        List<Product> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> v = Csv.parse(line);
                if (v.size() < 7) continue;
                result.add(new Product(v.get(0), v.get(1), Double.parseDouble(v.get(2)), Integer.parseInt(v.get(3)),
                        parseDate(v.get(4)), v.get(5), Boolean.parseBoolean(v.get(6))));
            }
        }
        result.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    public synchronized void writeProducts(List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,price,quantity,expiryDate,validityPeriod,active");
        for (Product p : products) {
            lines.add(Csv.line(p.getId(), p.getName(), Double.toString(p.getPrice()), Integer.toString(p.getQuantity()),
                    p.getExpiryDate() == null ? "" : p.getExpiryDate().toString(), p.getValidityPeriod(), Boolean.toString(p.isActive())));
        }
        atomicWrite(path(PRODUCTS), lines);
    }

    public synchronized List<Seller> readSellers() throws IOException {
        Path file = path(SELLERS);
        List<Seller> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> v = Csv.parse(line);
                if (v.size() < 5) continue;
                result.add(new Seller(v.get(0), v.get(1), v.get(2), v.get(3), Boolean.parseBoolean(v.get(4))));
            }
        }
        result.sort(Comparator.comparing(Seller::getName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    public synchronized void writeSellers(List<Seller> sellers) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,passwordHash,gender,active");
        for (Seller s : sellers) {
            lines.add(Csv.line(s.getId(), s.getName(), s.getPasswordHash(), s.getGender(), Boolean.toString(s.isActive())));
        }
        atomicWrite(path(SELLERS), lines);
    }

    public synchronized List<Admin> readAdmins() throws IOException {
        Path file = path(ADMINS);
        List<Admin> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> v = Csv.parse(line);
                if (v.size() < 4) continue;
                result.add(new Admin(v.get(0), v.get(1), v.get(2), Boolean.parseBoolean(v.get(3))));
            }
        }
        return result;
    }

    public synchronized void writeAdmins(List<Admin> admins) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,passwordHash,active");
        for (Admin a : admins) {
            lines.add(Csv.line(a.getId(), a.getName(), a.getPasswordHash(), Boolean.toString(a.isActive())));
        }
        atomicWrite(path(ADMINS), lines);
    }

    public synchronized List<OrderSummary> readOrders() throws IOException {
        Path file = path(ORDERS);
        List<OrderSummary> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> v = Csv.parse(line);
                if (v.size() < 7) continue;
                result.add(new OrderSummary(v.get(0), LocalDateTime.parse(v.get(1), DATE_TIME), v.get(2),
                        Double.parseDouble(v.get(3)), Double.parseDouble(v.get(4)), Double.parseDouble(v.get(5)), Integer.parseInt(v.get(6))));
            }
        }
        result.sort(Comparator.comparing(OrderSummary::getDateTime).reversed());
        return result;
    }

    public synchronized void appendOrder(OrderSummary order) throws IOException {
        Path file = path(ORDERS);
        if (!Files.exists(file)) writeLines(file, List.of("id,dateTime,operatorId,subtotal,discount,total,itemCount"));
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(Csv.line(order.getId(), order.getDateTime().format(DATE_TIME), order.getOperatorId(),
                    Double.toString(order.getSubtotal()), Double.toString(order.getDiscount()), Double.toString(order.getTotal()), Integer.toString(order.getItemCount())));
            writer.newLine();
        }
    }

    private void migrateProductsIfNeeded() throws IOException {
        Path target = path(PRODUCTS);
        if (Files.exists(target)) return;
        List<Product> products = new ArrayList<>();
        Path source = legacy("PRODUCTS.txt");
        if (Files.exists(source)) {
            for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
                String[] p = line.trim().split("\\s+");
                if (p.length < 6) continue;
                try {
                    products.add(new Product(p[0], p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3]), parseDate(p[4]), p[5], true));
                } catch (RuntimeException ignored) { }
            }
        }
        writeProducts(products);
    }

    private void migrateSellersIfNeeded() throws IOException {
        Path target = path(SELLERS);
        if (Files.exists(target)) return;
        List<Seller> sellers = new ArrayList<>();
        Path source = legacy("seller.txt");
        if (Files.exists(source)) {
            for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
                String[] p = line.trim().split("\\s+");
                if (p.length < 4) continue;
                sellers.add(new Seller(p[0], p[3], PasswordHasher.hash(p[1].toCharArray()), p[2], true));
            }
        }
        writeSellers(sellers);
    }

    private void migrateAdminsIfNeeded() throws IOException {
        Path target = path(ADMINS);
        if (Files.exists(target)) return;
        List<Admin> admins = new ArrayList<>();
        Path source = legacy("admin.txt");
        if (Files.exists(source)) {
            for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
                String[] p = line.trim().split("\\s+");
                if (p.length < 4) continue;
                admins.add(new Admin(p[0], p[3], PasswordHasher.hash(p[1].toCharArray()), true));
            }
        }
        writeAdmins(admins);
    }

    private Path legacy(String name) {
        Path candidate = legacyDir.resolve(name);
        if (Files.exists(candidate)) return candidate;
        return Paths.get(name);
    }

    private Path path(String name) { return dataDir.resolve(name); }

    private void atomicWrite(Path target, List<String> lines) throws IOException {
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        writeLines(temp, lines);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void writeLines(Path path, List<String> lines) throws IOException {
        Files.createDirectories(path.getParent());
        Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try { return LocalDate.parse(value); } catch (RuntimeException ignored) { return null; }
    }
}
