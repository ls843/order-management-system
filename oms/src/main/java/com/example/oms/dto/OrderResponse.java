package com.example.oms.dto;

import com.example.oms.domain.enums.OrderSide;
import com.example.oms.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id, String customerId, OrderSide side,
    List<OrderItemResponse> items, BigDecimal totalAmount,
    OrderStatus status, Instant createdAt, Instant updatedAt, long version
) {
  public record OrderItemResponse(String sku, String name, int quantity, BigDecimal price, BigDecimal lineAmount) {}
}
