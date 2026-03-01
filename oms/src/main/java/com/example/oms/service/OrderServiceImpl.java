package com.example.oms.service;

import com.example.oms.domain.Order;
import com.example.oms.domain.OrderItem;
import com.example.oms.domain.enums.OrderEventType;
import com.example.oms.dto.PlaceOrderRequest;
import com.example.oms.exceptions.InvalidOrderException;
import com.example.oms.exceptions.OrderNotFoundException;
import com.example.oms.exceptions.OrderStateException;
import com.example.oms.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class OrderServiceImpl implements OrderService {

  private final OrderRepository repository;
  private final OrderProcessor processor;
  private final AuditLogWriter audit;
  private final Clock clock;

  public OrderServiceImpl(OrderRepository repository, OrderProcessor processor, AuditLogWriter audit, Clock clock) {
    this.repository = repository;
    this.processor = processor;
    this.audit = audit;
    this.clock = clock;
  }

  @Override
  public Order place(PlaceOrderRequest req) {
    validate(req);
    Instant now = Instant.now(clock);
    List<OrderItem> items = req.items().stream()
        .map(i -> new OrderItem(i.sku(), i.name(), i.quantity(), i.price()))
        .toList();

    BigDecimal total = items.stream().map(OrderItem::lineAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    Order order = new Order(UUID.randomUUID(), req.customerId(), req.side(), items, total,
        com.example.oms.domain.enums.OrderStatus.NEW, now, now, 0);

    repository.save(order);
    audit.publish(new AuditLogWriter.OrderEvent(order.id(), order.customerId(), order.side().name(),
        order.totalAmount(), order.status(), OrderEventType.CREATED, now));

    processor.processAsync(order, updated -> repository.save(updated));
    return order;
  }

  @Override
  public Order get(UUID id) {
    return repository.findById(id).orElseThrow(() -> new OrderNotFoundException("Order " + id + " not found"));
  }

  @Override
  public Order cancel(UUID id) {
    Order current = get(id);
    if (current.status() == com.example.oms.domain.enums.OrderStatus.FILLED || current.status() == com.example.oms.domain.enums.OrderStatus.CANCELLED) {
      throw new OrderStateException("Cannot cancel order in status: " + current.status());
    }
    Order cancelled = current.withStatus(com.example.oms.domain.enums.OrderStatus.CANCELLED, Instant.now(clock));
    repository.save(cancelled);
    audit.publish(new AuditLogWriter.OrderEvent(cancelled.id(), cancelled.customerId(), cancelled.side().name(),
        cancelled.totalAmount(), cancelled.status(), OrderEventType.CANCELLED, Instant.now(clock)));
    return cancelled;
  }

  @Override
  public List<Order> list() {
    return repository.findAll();
  }

  private void validate(PlaceOrderRequest req) {
    if (req.items().stream().anyMatch(i -> i.quantity() <= 0)) {
      throw new InvalidOrderException("Quantity must be > 0");
    }
  }
}
