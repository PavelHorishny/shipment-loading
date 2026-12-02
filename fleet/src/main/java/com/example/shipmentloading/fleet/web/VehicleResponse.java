package com.example.shipmentloading.fleet.web;

import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.VehicleStatus;

import java.util.Set;
import java.util.UUID;

public record VehicleResponse(
        UUID id,
        String registrationNumber,
        int lengthCm,
        int widthCm,
        int heightCm,
        long volumeCm3,
        int maxPayloadKg,
        Set<Equipment> equipment,
        String homeBranchId,
        VehicleStatus status
) {

}
