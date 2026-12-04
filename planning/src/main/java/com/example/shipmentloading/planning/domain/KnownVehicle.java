package com.example.shipmentloading.planning.domain;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record KnownVehicle(
        UUID vehicleId,
        String registrationNumber,
        String homeBranchId,
        int maxPayloadKg,
        long volumeCm3,
        List<String> equipment
) {
    public KnownVehicle {
        Objects.requireNonNull(vehicleId, "vehicleId must not be null");
        Objects.requireNonNull(homeBranchId, "homeBranchId must not be null");
        equipment = equipment == null ? List.of() : List.copyOf(equipment);
    }
}
