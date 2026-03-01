package com.example.oms.service;

import com.example.oms.domain.Order;
import com.example.oms.dto.PlaceOrderRequest;

import java.util.List;
import java.util.UUID;

public interface OrderService {
  Order place(PlaceOrderRequest request);
  Order get(UUID id);
  Order cancel(UUID id);
  List<Order> list();
}
