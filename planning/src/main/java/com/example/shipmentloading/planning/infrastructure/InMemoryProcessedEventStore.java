package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.planning.application.ProcessedEventStore;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryProcessedEventStore implements ProcessedEventStore {

    private final Set<UUID> processedIds = ConcurrentHashMap.newKeySet();

    @Override
    public boolean isProcessed(UUID eventId) {
        return processedIds.contains(eventId);
    }

    @Override
    public boolean tryMarkAsProcessed(UUID eventId) {
        return processedIds.add(eventId);
    }

    @Override
    public void unmark(UUID eventId) {
        processedIds.remove(eventId);
    }

//    @Override
//    public void markAsProcessed(UUID eventId) {
//        processedIds.add(eventId);
//    }
}
