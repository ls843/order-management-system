package com.example.oms.web;

import com.example.oms.dto.PlaceOrderRequest;
import com.example.oms.dto.OrderResponse;
import com.example.oms.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  public ResponseEntity<OrderResponse> place(@RequestBody @Valid PlaceOrderRequest request) {
    var order = orderService.place(request);
    return ResponseEntity.ok(OrderMapper.toResponse(order));
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderResponse> get(@PathVariable UUID id) {
    return ResponseEntity.ok(OrderMapper.toResponse(orderService.get(id)));
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<OrderResponse> cancel(@PathVariable UUID id) {
    return ResponseEntity.ok(OrderMapper.toResponse(orderService.cancel(id)));
  }

  @GetMapping
  public ResponseEntity<java.util.List<OrderResponse>> list() {
    return ResponseEntity.ok(orderService.list().stream().map(OrderMapper::toResponse).toList());
  }
}
