package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.ProcessedEventStore;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class JpaProcessedEventStore implements ProcessedEventStore {

    private final SpringDataProcessedMessageRepository repository;

    @Override
    public boolean isProcessed(UUID eventId) {
            return repository.existsById(eventId);
    }

    @Override
    public void markAsProcessed(UUID eventId) {
            repository.save(new ProcessedMessageEntity(eventId));
    }
}
