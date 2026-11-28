package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.fleet.application.VehicleEventPublisher;
import com.example.shipmentloading.fleet.domain.Vehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class KafkaVehicleEventPublisher implements VehicleEventPublisher {

    private final KafkaTemplate<String,String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    @Override
    public void publishVehicleRegistered(Vehicle vehicle) {
        List<String> equipment = vehicle.getEquipment().stream()
                .map(Enum::name)
                .sorted()
                .toList();

        VehicleRegisteredEvent event = VehicleRegisteredEvent.of(
                vehicle.getId(),
                vehicle.getRegistrationNumber().value(),
                vehicle.getHomeBranchId(),
                vehicle.getCargoSpace().maxPayloadKg(),
                vehicle.getCargoSpace().volumeCm3(),
                equipment
        );

        String key = vehicle.getId().toString();
        String json = jsonMapper.writeValueAsString(event);

        kafkaTemplate.send(Topics.FLEET_VEHICLE_EVENTS, key, json)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("[fleet] Failed to publish VehicleRegistered for vehicle {}", key, error);
                    } else {
                        log.info("[fleet] Published VehicleRegistered for vehicle {} to partition {}",
                                key, result.getRecordMetadata().partition());
                    }
                });
    }
}
