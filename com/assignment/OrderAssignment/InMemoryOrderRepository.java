package com.assignment.OrderAssignment;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository {
    private final Map<String, Order> store = new ConcurrentHashMap<>();

    public void save(Order o) { store.put(o.getId(), o); }
    public Optional<Order> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public List<Order> findAll() { return new ArrayList<>(store.values()); }
}