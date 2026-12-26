package com.example.shipmentloading.planning.application;

import java.util.UUID;

public class EventAlreadyProcessedException extends RuntimeException {
  public EventAlreadyProcessedException(UUID eventId, Throwable cause) {
    super("Event already processed: " + eventId, cause);
  }

  public EventAlreadyProcessedException(UUID eventId) {
    super("Event already processed: " + eventId);
  }
}
