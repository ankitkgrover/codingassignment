package com.assignment.OrderAssignment;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OrderStatusScheduler {
    private final InMemoryOrderRepository orderRepo;

    public OrderStatusScheduler(InMemoryOrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public void start() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        //scheduler.scheduleAtFixedRate(this::updatePendingOrders, 0, 5, TimeUnit.MINUTES);
        scheduler.scheduleAtFixedRate(this::updatePendingOrders, 0, 10, TimeUnit.SECONDS);
        System.out.println("OrderStatusScheduler started (runs every 10 Seconds for Demo)");
    }

    private void updatePendingOrders() {
        System.out.println("\n[Background Job] Checking for PENDING orders...");
        List<Order> orders = orderRepo.findAll();
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.PENDING) {
                order.setStatus(OrderStatus.PROCESSING);
                orderRepo.save(order);
                System.out.println("[Background Job] Updated order " + order.getId() + " to PROCESSING");
            }
        }
    }
}
