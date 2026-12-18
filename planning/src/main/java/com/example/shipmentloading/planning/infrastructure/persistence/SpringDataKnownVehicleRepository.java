package com.example.shipmentloading.planning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataKnownVehicleRepository extends JpaRepository<KnownVehicleEntity, UUID> {
}
