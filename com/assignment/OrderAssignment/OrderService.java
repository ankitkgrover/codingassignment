package com.assignment.OrderAssignment;

import java.util.Objects;

public class OrderService {
    private final InMemoryOrderRepository orderRepo;
    private final InMemoryProductRepository productRepo;
    private final InventoryService inventory;
    private final PaymentService payment;

    public OrderService(InMemoryOrderRepository orderRepo,
                        InMemoryProductRepository productRepo,
                        InventoryService inventory,
                        PaymentService payment) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
        this.inventory = inventory;
        this.payment = payment;
    }

    /**
     * Place an order. This method:
     * 1) checks product existence
     * 2) reserves inventory
     * 3) charges payment
     * 4) persists order and updates status
     *
     * In case of payment failure it releases inventory and marks order FAILED.
     */
    public Order placeOrder(String customerId, java.util.Map<String, Integer> productQuantities) {
        Objects.requireNonNull(customerId);
        if (productQuantities == null || productQuantities.isEmpty()) {
            throw new IllegalArgumentException("No items in order");
        }

        Order order = new Order(customerId);

        // Add items & reserve inventory
        for (var entry : productQuantities.entrySet()) {
            String pid = entry.getKey();
            int qty = entry.getValue();
            Product p = productRepo.findById(pid).orElseThrow(() -> new IllegalArgumentException("Unknown product " + pid));
            // reserve inventory
            boolean reserved = inventory.reserve(pid, qty);
            if (!reserved) {
                // release any previously reserved items
                order.getItems().forEach(i -> inventory.release(i.getProduct().getId(), i.getQuantity()));
                throw new IllegalStateException("Out of stock for product " + pid);
            }
            order.addItem(new OrderItem(p, qty));
        }

        double total = order.totalAmount();
        order.setStatus(OrderStatus.PENDING);
        orderRepo.save(order); // save intermediate state

        // charge payment
        boolean paid = payment.charge(customerId, total);
        if (!paid) {
            // release inventory
            order.getItems().forEach(i -> inventory.release(i.getProduct().getId(), i.getQuantity()));
            order.setStatus(OrderStatus.PENDING);
            orderRepo.save(order);
            return order;
        }
        orderRepo.save(order);

        // here we could enqueue for shipping, etc.
        return order;
    }

    public Order shipOrder(String orderId) {
        var opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new IllegalArgumentException("Unknown order " + orderId);
        Order o = opt.get();
        if (o.getStatus() != OrderStatus.PROCESSING) {
            throw new IllegalStateException("Order not ready to ship: status=" + o.getStatus());
        }
        o.setStatus(OrderStatus.SHIPPED);
        orderRepo.save(o);
        return o;
    }

    public Order deliveredOrder(String orderId) {
        var opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new IllegalArgumentException("Unknown order " + orderId);
        Order o = opt.get();
        if (o.getStatus() != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order not yet Delivered: status=" + o.getStatus());
        }
        o.setStatus(OrderStatus.DELIVERED);
        orderRepo.save(o);
        return o;
    }

    public Order cancelOrder(String orderId) {
        var opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new IllegalArgumentException("Unknown order " + orderId);
        Order o = opt.get();
        if (o.getStatus() == OrderStatus.SHIPPED || o.getStatus() == OrderStatus.PROCESSING || o.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel order with status : "+ o.getStatus());
        }
        if (o.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Already Cancelled order");
        }
        // release inventory
        o.getItems().forEach(i -> inventory.release(i.getProduct().getId(), i.getQuantity()));
        o.setStatus(OrderStatus.CANCELLED);
        orderRepo.save(o);
        return o;
    }

    public Order getOrderById(String orderId) {
    return orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
        }
}