package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.domain.KnownVehicle;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryKnownVehicleRepository implements KnownVehicleRepository {

    private final Map<UUID, KnownVehicle> vehicles = new ConcurrentHashMap<>();


    @Override
    public void save(KnownVehicle vehicle) {
        vehicles.put(vehicle.vehicleId(), vehicle);
    }

    @Override
    public Optional<KnownVehicle> findById(UUID vehicleId) {
        return Optional.ofNullable(vehicles.get(vehicleId));
    }

    @Override
    public int count() {
        return vehicles.size();
    }
}
