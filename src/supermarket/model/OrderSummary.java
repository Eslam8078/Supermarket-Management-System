package supermarket.model;

import java.time.LocalDateTime;

public final class OrderSummary {
    private final String id;
    private final LocalDateTime dateTime;
    private final String operatorId;
    private final double subtotal;
    private final double discount;
    private final double total;
    private final int itemCount;

    public OrderSummary(String id, LocalDateTime dateTime, String operatorId, double subtotal, double discount, double total, int itemCount) {
        this.id = id;
        this.dateTime = dateTime;
        this.operatorId = operatorId;
        this.subtotal = subtotal;
        this.discount = discount;
        this.total = total;
        this.itemCount = itemCount;
    }

    public String getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getOperatorId() { return operatorId; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
    public int getItemCount() { return itemCount; }
}
