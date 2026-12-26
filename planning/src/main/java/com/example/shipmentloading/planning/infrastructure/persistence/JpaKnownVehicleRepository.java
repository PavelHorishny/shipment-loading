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

    @Override
    public void save(KnownVehicle vehicle) {
        springDataRepository.save(toEntity(vehicle));
    }

    @Override
    public Optional<KnownVehicle> findById(UUID vehicleId) {
        return springDataRepository.findWithEquipmentById(vehicleId).map(this::toDomain);
    }

    @Override
    public int count() {
        return (int) springDataRepository.count();
    }

    private KnownVehicleEntity toEntity(KnownVehicle vehicle){
        KnownVehicleEntity entity = new KnownVehicleEntity();
        entity.setVehicleId(vehicle.vehicleId());
        entity.setRegistrationNumber(vehicle.registrationNumber());
        entity.setHomeBranchId(vehicle.homeBranchId());
        entity.setMaxPayloadKg(vehicle.maxPayloadKg());
        entity.setVolumeCm3(vehicle.volumeCm3());
        entity.setEquipment(new HashSet<>(vehicle.equipment()));
        return entity;
    }
    private KnownVehicle toDomain(KnownVehicleEntity entity){
        return new KnownVehicle(
                entity.getVehicleId(),
                entity.getRegistrationNumber(),
                entity.getHomeBranchId(),
                entity.getMaxPayloadKg(),
                entity.getVolumeCm3(),
                List.copyOf(entity.getEquipment())
        );
    }
}
