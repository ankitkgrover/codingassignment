package com.assignment.OrderAssignment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    private final String id;
    private final String customerId;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status;
    private final Instant createdAt;

    public Order(String customerId) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }

    public double totalAmount() {
        return items.stream().mapToDouble(OrderItem::lineTotal).sum();
    }

    @Override
    public String toString() {
        return "Order{" + id + ", customer=" + customerId + ", items=" + items.size() + ", total=" + totalAmount() + ", status=" + status + "}";
    }
}
