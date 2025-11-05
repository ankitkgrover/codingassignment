package com.assignment.OrderAssignment;

public class PaymentService {
    /**
     * Simulate a payment. In real system integrate with gateway.
     * Return true if paid, false if payment fails.
     */
    public boolean charge(String customerId, double amount) {
        // For demo: fail if amount > 1000.0 (simulate card limit/failure)
        System.out.printf("Charging customer=%s amount=%.2f%n", customerId, amount);
        // Always success
        System.out.println("PaymentService: payment successful");
        return true;
    }
}