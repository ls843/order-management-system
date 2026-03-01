package com.example.oms.service;

import com.example.oms.domain.Order;
import com.example.oms.domain.enums.OrderEventType;
import com.example.oms.domain.enums.OrderStatus;

import java.time.Clock;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.ExecutorService;

public class OrderProcessor {
  private final ExecutorService executor;
  private final AuditLogWriter audit;
  private final Clock clock;
  private final Random random = new Random();

  public OrderProcessor(ExecutorService executor, AuditLogWriter audit, Clock clock) {
    this.executor = executor;
    this.audit = audit;
    this.clock = clock;
  }

  public void processAsync(Order order, java.util.function.Consumer<Order> onUpdate) {
    executor.submit(() -> {
      Instant now = Instant.now(clock);
      Order accepted = order.withStatus(OrderStatus.ACCEPTED, now);
      audit.publish(new AuditLogWriter.OrderEvent(accepted.id(), accepted.customerId(),
          accepted.side().name(), accepted.totalAmount(), accepted.status(), OrderEventType.ACCEPTED, now));
      onUpdate.accept(accepted);

      try { Thread.sleep(200 + random.nextInt(500)); } catch (InterruptedException ignored) {}

      boolean success = random.nextDouble() < 0.9;
      Order finalState = accepted.withStatus(success ? OrderStatus.FILLED : OrderStatus.REJECTED, Instant.now(clock));
      audit.publish(new AuditLogWriter.OrderEvent(finalState.id(), finalState.customerId(),
          finalState.side().name(), finalState.totalAmount(), finalState.status(),
          success ? OrderEventType.FILLED : OrderEventType.REJECTED, Instant.now(clock)));
      onUpdate.accept(finalState);
    });
  }
}
