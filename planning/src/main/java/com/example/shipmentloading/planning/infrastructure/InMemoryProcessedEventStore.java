package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.planning.application.EventAlreadyProcessedException;
import com.example.shipmentloading.planning.application.ProcessedEventStore;
import org.springframework.dao.DuplicateKeyException;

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
    public void markAsProcessed(UUID eventId) {
        if (!processedIds.add(eventId)) {
            throw new EventAlreadyProcessedException(eventId);
        }
    }

}
