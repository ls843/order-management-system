package com.example.oms.util;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonUtils {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private JsonUtils(){}
  public static String toJson(Object o) {
    try { return MAPPER.writeValueAsString(o); }
    catch (Exception e) { throw new RuntimeException(e); }
  }
}
