package com.example.oms.domain;

import java.math.BigDecimal;

public record OrderItem(String sku, String name, int quantity, BigDecimal price) {
  public BigDecimal lineAmount() {
    return price.multiply(BigDecimal.valueOf(quantity));
  }
}
