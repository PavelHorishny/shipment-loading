package com.example.shipmentloading.planning.infrastructure;

public class UnsupportedEventVersionException extends NonRetryableEventException {
  public UnsupportedEventVersionException(String eventType, int version) {

    super("Unsupported version " + version + " of event " + eventType);
  }
}
