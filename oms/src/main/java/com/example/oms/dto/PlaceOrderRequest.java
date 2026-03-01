package com.example.oms.dto;

import com.example.oms.domain.enums.OrderSide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PlaceOrderRequest(
    @NotBlank String customerId,
    @NotNull OrderSide side,
    @NotEmpty List<@Valid OrderItemRequest> items
) {}
