package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.planning.domain.KnownVehicle;

import java.util.Optional;
import java.util.UUID;

public interface KnownVehicleRepository {

    void save(KnownVehicle vehicle);

    Optional<KnownVehicle> findById(UUID vehicleId);

    int count();
}
