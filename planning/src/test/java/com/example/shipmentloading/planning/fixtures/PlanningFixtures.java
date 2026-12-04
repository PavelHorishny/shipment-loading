package com.example.shipmentloading.planning.fixtures;

import com.example.shipmentloading.events.VehicleRegisteredEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class PlanningFixtures {

    public static final String DEFAULT_REGISTRATION = "WX12345";
    public static final String DEFAULT_BRANCH = "WAW-1";

    private PlanningFixtures() {
    }

    public static VehicleRegisteredEvent aVehicleRegisteredEvent() {
        return aVehicleRegisteredEvent(UUID.randomUUID());
    }

    public static VehicleRegisteredEvent aVehicleRegisteredEvent(UUID eventId) {
        return new VehicleRegisteredEvent(
                eventId,
                VehicleRegisteredEvent.TYPE,
                VehicleRegisteredEvent.CURRENT_VERSION,
                Instant.now(),
                UUID.randomUUID(),
                DEFAULT_REGISTRATION,
                DEFAULT_BRANCH,
                3500,
                36_000_000L,
                List.of("ADR", "TAIL_LIFT"));
    }
}