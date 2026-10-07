package supermarket.service;

import supermarket.model.OrderSummary;
import supermarket.model.Product;
import supermarket.model.Seller;
import supermarket.repository.DataStore;

import java.io.IOException;
import java.util.List;

public final class DashboardService {
    private final DataStore store;
    public DashboardService(DataStore store) { this.store = store; }

    public List<Product> products() throws IOException { return store.readProducts(); }
    public List<Seller> sellers() throws IOException { return store.readSellers(); }
    public List<OrderSummary> orders() throws IOException { return store.readOrders(); }
}
