package com.example.shipmentloading.planning.application;

import java.util.UUID;

public interface ProcessedEventStore {

    boolean isProcessed(UUID eventId);

    boolean tryMarkAsProcessed(UUID eventId);

}
