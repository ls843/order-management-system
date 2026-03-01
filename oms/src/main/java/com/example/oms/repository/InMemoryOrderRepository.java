package com.example.oms.repository;

import com.example.oms.domain.Order;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

  private final ConcurrentHashMap<java.util.UUID, Order> store = new ConcurrentHashMap<>();

  @Override
  public Order save(Order order) {
    store.put(order.id(), order);
    return order;
  }

  @Override
  public Optional<Order> findById(UUID id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public List<Order> findAll() {
    return List.copyOf(store.values());
  }

  @Override
  public void deleteAll() {
    store.clear();
  }
}
