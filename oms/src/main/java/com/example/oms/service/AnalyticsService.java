package com.example.oms.service;

import com.example.oms.domain.Order;
import com.example.oms.domain.enums.OrderSide;
import com.example.oms.domain.enums.OrderStatus;
import com.example.oms.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {

  private final OrderRepository repository;

  public AnalyticsService(OrderRepository repository) {
    this.repository = repository;
  }

  public BigDecimal totalAmount() {
    return repository.findAll().stream()
        .map(Order::totalAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public Map<OrderSide, Long> totalBySideCount() {
    return repository.findAll().stream()
        .collect(Collectors.groupingBy(Order::side, Collectors.counting()));
  }

  public Map<OrderSide, BigDecimal> totalBySideAmount() {
    return repository.findAll().stream()
        .collect(Collectors.groupingBy(Order::side,
            Collectors.reducing(BigDecimal.ZERO, Order::totalAmount, BigDecimal::add)));
  }

  public Map.Entry<String, BigDecimal> topCustomerByVolume() {
    return repository.findAll().stream()
        .collect(Collectors.groupingBy(Order::customerId,
            Collectors.reducing(BigDecimal.ZERO, Order::totalAmount, BigDecimal::add)))
        .entrySet().stream()
        .max(Map.Entry.comparingByValue(Comparator.naturalOrder()))
        .orElse(null);
  }

  public Map<OrderStatus, Long> groupByStatusCount() {
    return repository.findAll().stream()
        .collect(Collectors.groupingBy(Order::status, Collectors.counting()));
  }
}
