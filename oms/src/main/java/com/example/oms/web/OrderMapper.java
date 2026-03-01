package com.example.oms.web;

import com.example.oms.domain.Order;
import com.example.oms.domain.OrderItem;
import com.example.oms.dto.OrderResponse;

public final class OrderMapper {
  private OrderMapper(){}
  public static OrderResponse toResponse(Order o) {
    return new OrderResponse(
        o.id(), o.customerId(), o.side(),
        o.items().stream().map(OrderMapper::toItem).toList(),
        o.totalAmount(), o.status(), o.createdAt(), o.updatedAt(), o.version()
    );
  }
  private static OrderResponse.OrderItemResponse toItem(OrderItem i) {
    return new OrderResponse.OrderItemResponse(i.sku(), i.name(), i.quantity(), i.price(), i.lineAmount());
  }
}
