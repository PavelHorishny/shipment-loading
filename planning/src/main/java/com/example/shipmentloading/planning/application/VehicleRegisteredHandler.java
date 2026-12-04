package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class VehicleRegisteredHandler {

    private final KnownVehicleRepository knownVehicleRepository;
    private final ProcessedEventStore processedEventStore;

    public void handle(VehicleRegisteredEvent event){
        if(processedEventStore.isProcessed(event.eventId())){
            log.info("[planning] Duplicate event {} skipping", event.eventId());
            return;
        }

        KnownVehicle vehicle = new KnownVehicle(
                event.vehicleId(),
                event.registrationNumber(),
                event.homeBranchId(),
                event.maxPayloadKg(),
                event.volumeCm3(),
                event.equipment());

        knownVehicleRepository.save(vehicle);
        processedEventStore.markAsProcessed(event.eventId());

        log.info("[planning] Known vehicle {} ({}) stored, branch {}",vehicle.registrationNumber(),vehicle.vehicleId(),vehicle.homeBranchId());

    }
}
