package com.example.oms.config;

import com.example.oms.service.AuditLogWriter;
import com.example.oms.service.FileAuditLogWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class AppConfig {

  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean(destroyMethod = "shutdown")
  public ExecutorService executorService() {
    int poolSize = Math.max(4, Runtime.getRuntime().availableProcessors());
    return Executors.newFixedThreadPool(poolSize);
  }

  @Bean(initMethod = "start", destroyMethod = "stop")
  public AuditLogWriter auditLogWriter() {
    return new FileAuditLogWriter("./data/order-audit.log");
  }
}
