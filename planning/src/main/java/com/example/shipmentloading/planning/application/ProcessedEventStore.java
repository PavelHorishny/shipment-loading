package com.example.shipmentloading.planning.application;

import java.util.UUID;

public interface ProcessedEventStore {

    boolean isProcessed(UUID eventId);

    //void markAsProcessed(UUID eventId);

    boolean tryMarkAsProcessed(UUID eventId);

    void unmark(UUID eventId);
}
