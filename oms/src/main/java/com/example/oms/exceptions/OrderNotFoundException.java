package com.example.oms.exceptions;
public class OrderNotFoundException extends RuntimeException {
  public OrderNotFoundException(String msg) { super(msg); }
}
