package com.example.shipmentloading.events;

import java.time.Instant;
import java.util.UUID;

public record EventProcessingFailedEvent(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        UUID causationEventId,
        String causationEventType,
        String failedBy,
        String reasonCode,
        String reasonMessage
) {
    public static final String TYPE = "EventProcessingFailed";
    public static final int CURRENT_VERSION = 1;
}
