package com.example.oms.service;

import com.example.oms.util.JsonUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.*;

public class FileAuditLogWriter implements AuditLogWriter {
  private final Path filePath;
  private final BlockingQueue<OrderEvent> queue = new LinkedBlockingQueue<>(10_000);
  private volatile boolean running = false;
  private Thread worker;

  public FileAuditLogWriter(String file) {
    this.filePath = Paths.get(file);
  }

  @Override
  public void start() {
    try {
      Files.createDirectories(filePath.getParent());
      if (!Files.exists(filePath)) Files.createFile(filePath);
    } catch (IOException e) {
      throw new RuntimeException("Failed to init audit log file", e);
    }
    running = true;
    worker = new Thread(this::runLoop, "audit-log-writer");
    worker.setDaemon(true);
    worker.start();
  }

  private void runLoop() {
    try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
      while (running || !queue.isEmpty()) {
        OrderEvent ev = queue.poll(500, TimeUnit.MILLISECONDS);
        if (ev != null) {
          writer.write(JsonUtils.toJson(ev));
          writer.newLine();
          writer.flush();
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @Override
  public void publish(OrderEvent event) {
    if (!queue.offer(event)) {
      queue.poll();
      queue.offer(event);
    }
  }

  @Override
  public void stop() {
    running = false;
    if (worker != null) {
      try { worker.join(3000); } catch (InterruptedException ignored) {}
    }
  }
}
