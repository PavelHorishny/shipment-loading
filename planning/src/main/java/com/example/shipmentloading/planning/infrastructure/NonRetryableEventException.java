package com.example.shipmentloading.planning.infrastructure;

public abstract class NonRetryableEventException extends RuntimeException {

  protected NonRetryableEventException(String message) {
    super(message);
  }

  protected NonRetryableEventException(String message, Throwable cause) {
    super(message,cause);
  }
}
