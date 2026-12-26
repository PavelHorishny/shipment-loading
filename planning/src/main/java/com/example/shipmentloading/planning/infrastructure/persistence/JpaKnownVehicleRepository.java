package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaKnownVehicleRepository implements KnownVehicleRepository {

    private final SpringDataKnownVehicleRepository springDataRepository;
    private final KnownVehiclePersistenceMapper mapper;

    @Override
    public void save(KnownVehicle vehicle) {
        springDataRepository.save(mapper.toEntity(vehicle));
    }

    @Override
    public Optional<KnownVehicle> findById(UUID vehicleId) {
        return springDataRepository.findWithEquipmentById(vehicleId).map(mapper::toDomain);
    }

    @Override
    public int count() {
        return (int) springDataRepository.count();
    }

}
