package com.example.shipmentloading.planning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataKnownVehicleRepository extends JpaRepository<KnownVehicleEntity, UUID> {
    @Query("select v from KnownVehicleEntity v left join fetch v.equipment where v.vehicleId = :id")
    Optional<KnownVehicleEntity> findWithEquipmentById(@Param("id") UUID id);
}
