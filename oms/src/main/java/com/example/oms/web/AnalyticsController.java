package com.example.oms.web;

import com.example.oms.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {
  private final AnalyticsService analytics;

  public AnalyticsController(AnalyticsService analytics) {
    this.analytics = analytics;
  }

  @GetMapping("/summary")
  public ResponseEntity<Map<String, Object>> summary() {
    return ResponseEntity.ok(Map.of(
        "totalAmount", analytics.totalAmount(),
        "buySellCount", analytics.totalBySideCount(),
        "buySellAmount", analytics.totalBySideAmount(),
        "topCustomerByVolume", analytics.topCustomerByVolume(),
        "groupByStatusCount", analytics.groupByStatusCount()
    ));
  }
}
