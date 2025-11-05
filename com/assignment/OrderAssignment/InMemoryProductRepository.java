package com.assignment.OrderAssignment;

import java.util.*;

public class InMemoryProductRepository {
    private final Map<String, Product> store = new HashMap<>();

    public void save(Product p) { store.put(p.getId(), p); }
    public Optional<Product> findById(String id) { return Optional.ofNullable(store.get(id)); }
    public List<Product> findAll() { return new ArrayList<>(store.values()); }
}
