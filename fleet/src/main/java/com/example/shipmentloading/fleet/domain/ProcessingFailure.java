package com.example.shipmentloading.fleet.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ProcessingFailure(
        UUID id,
        UUID causationEventId,
        String causationEventType,
        String messageKey,
        String failedBy,
        String reasonCode,
        String reasonMessage,
        Instant occurredAt,
        Instant receivedAt) {

    public ProcessingFailure {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(failedBy, "failedBy must not be null");
        Objects.requireNonNull(reasonCode, "reasonCode must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        Objects.requireNonNull(receivedAt, "receivedAt must not be null");
    }
}
