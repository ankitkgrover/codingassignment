package com.assignment.OrderAssignment;

import java.util.Map;

public class OrderProcessing {
    public static void main(String[] args) {
        // Setup repos/services
        InMemoryProductRepository productRepo = new InMemoryProductRepository();
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        InventoryService inventory = new InventoryService();
        PaymentService paymentService = new PaymentService();

        // Seed products
        Product p1 = new Product("p-1", "Widget", 9.99);
        Product p2 = new Product("p-2", "Gadget", 199.99);
        Product p3 = new Product("p-3", "ExpensiveThing", 1500.00);
        productRepo.save(p1);
        productRepo.save(p2);
        productRepo.save(p3);

        // Seed inventory
        inventory.setStock("p-1", 100);
        inventory.setStock("p-2", 10);
        inventory.setStock("p-3", 1);

        // Create order service
        OrderService orderService = new OrderService(orderRepo, productRepo, inventory, paymentService);

        // Start background job
        OrderStatusScheduler scheduler = new OrderStatusScheduler(orderRepo);
        scheduler.start();
        
        String currentOrderId = "";

        // Place a successful order
        try {
            System.out.println("=====================Placing Order1========================");
            var order1 = orderService.placeOrder("cust-111", Map.of("p-1", 2, "p-2", 1, "p-3",1));
            currentOrderId = order1.getId();
            // Ship it
            System.out.println("=====================ORDER1 (Failed to shipped)========================");
            orderService.shipOrder(order1.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
       
        try {
            // Wait 20 seconds before marking as shipped
            Thread.sleep(15_000); // 15 seconds delay
             System.out.println("=====================ORDER1 Shipped Successfully========================");
            Order currentOrder = orderService.getOrderById(currentOrderId);
            orderService.shipOrder(currentOrder.getId());
            System.out.println("Order after shipping: " + orderRepo.findById(currentOrder.getId()).get());

            Thread.sleep(10_000); // 10 seconds delay before deliver
            System.out.println("=====================ORDER1 Delivered Successfully========================");

            orderService.deliveredOrder(currentOrder.getId());
            System.out.println("Order after Delivered: " + orderRepo.findById(currentOrder.getId()).get());

        } catch (Exception e) {
        }


       // Failed to Cancel an order as Order moved to Processed
         try {
            System.out.println("=====================Placing Order2========================");
            var order2 = orderService.placeOrder("cust-222", Map.of("p-1", 1));
            Thread.sleep(20_000);
            System.out.println("=====================ORDER2 (Failed to Cancel)========================");
            orderService.cancelOrder(order2.getId());
            Thread.sleep(3_000);
        } catch (Exception e) {
            e.printStackTrace();
        }

         // Cancel an order successfully
         try {
            System.out.println("=====================Placing ORDER3=======================");
            var order3 = orderService.placeOrder("cust-333", Map.of("p-1", 1));
            System.out.println("Order before Cancelling is in Pending state: " + orderRepo.findById(order3.getId()).get());
            System.out.println("=====================ORDER3 Cancelled Successfully========================");
            orderService.cancelOrder(order3.getId());
            System.out.println("Order after Cancelled Successfully: " + orderRepo.findById(order3.getId()).get());
        } catch (Exception e) {
            e.printStackTrace();
        }


        System.out.println("=====================Final Step (Display All Orders) ========================");
        // Print all orders
        for (Order order : orderRepo.findAll()) {
            System.out.println(order);
        }
    }
}
