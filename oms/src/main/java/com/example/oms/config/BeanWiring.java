package com.example.oms.config;

import com.example.oms.repository.InMemoryOrderRepository;
import com.example.oms.repository.OrderRepository;
import com.example.oms.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.concurrent.ExecutorService;

@Configuration
public class BeanWiring {

  @Bean
  public OrderRepository orderRepository() {
    return new InMemoryOrderRepository();
  }

  @Bean
  public OrderProcessor orderProcessor(ExecutorService executor, AuditLogWriter auditLogWriter, Clock clock) {
    return new OrderProcessor(executor, auditLogWriter, clock);
  }

  @Bean
  public OrderService orderService(OrderRepository repository, OrderProcessor processor, AuditLogWriter audit, Clock clock) {
    return new OrderServiceImpl(repository, processor, audit, clock);
  }

  @Bean
  public AnalyticsService analyticsService(OrderRepository repository) {
    return new AnalyticsService(repository);
  }
}
