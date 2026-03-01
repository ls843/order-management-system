package com.example.oms.dto;

import java.time.Instant;

public record ErrorResponse(String code, String message, Instant timestamp) {}
