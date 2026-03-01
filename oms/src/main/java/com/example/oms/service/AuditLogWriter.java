package com.example.oms.service;

import com.example.oms.domain.enums.OrderEventType;
import com.example.oms.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface AuditLogWriter {
  record OrderEvent(UUID orderId, String customerId, String side,
                    BigDecimal totalAmount, OrderStatus status,
                    OrderEventType type, Instant at) {}

  void publish(OrderEvent event);
  void start();
  void stop();
}
