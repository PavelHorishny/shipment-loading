package com.example.shipmentloading.fleet.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataProcessingFailureRepository extends JpaRepository <ProcessingFailureEntity, UUID> {
    List<ProcessingFailureEntity> findByCausationEventId(UUID causationEventId);
}
