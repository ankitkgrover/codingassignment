package com.assignment.OrderAssignment;

import java.util.HashMap;
import java.util.Map;

public class InventoryService {
    private final Map<String, Integer> stock = new HashMap<>();

    public void setStock(String productId, int qty) {
        stock.put(productId, qty);
    }

    public boolean reserve(String productId, int qty) {
        int available = stock.getOrDefault(productId, 0);
        if (available >= qty) {
            stock.put(productId, available - qty);
            return true;
        }
        return false;
    }

    public void release(String productId, int qty) {
        stock.put(productId, stock.getOrDefault(productId, 0) + qty);
    }

    public int getAvailable(String productId) {
        return stock.getOrDefault(productId, 0);
    }
}
