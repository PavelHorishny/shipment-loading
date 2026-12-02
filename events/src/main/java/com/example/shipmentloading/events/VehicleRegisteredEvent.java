package com.example.shipmentloading.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VehicleRegisteredEvent(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        UUID vehicleId,
        String registrationNumber,
        String homeBranchId,
        int maxPayloadKg,
        long volumeCm3,
        List<String> equipment) {

    public static final String TYPE = "VehicleRegistered";
    public static final int CURRENT_VERSION = 1;


}
