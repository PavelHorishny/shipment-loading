package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

@Slf4j
@RequiredArgsConstructor
public class VehicleRegisteredHandler {

  private final KnownVehicleRepository knownVehicleRepository;
  private final ProcessedEventStore processedEventStore;
  private final TransactionOperations transaction;

  @Transactional
  public void handle(VehicleRegisteredEvent event) {

/*    if (processedEventStore.isProcessed(event.eventId())) {
      log.info("[planning] Duplicate event {} skipping", event.eventId());
      return;
    }*/

    try {
      //transaction.executeWithoutResult(status -> store(event));
      //TODO remove transactionalOperations everyWhere
      store(event);
    } catch (EventAlreadyProcessedException e) {
      log.info("[planning] Duplicate event {} detected by database, skipping", event.eventId());
    }
  }

  private void store(VehicleRegisteredEvent event) {
    processedEventStore.markAsProcessed(event.eventId());
    KnownVehicle vehicle =
        new KnownVehicle(
            event.vehicleId(),
            event.registrationNumber(),
            event.homeBranchId(),
            event.maxPayloadKg(),
            event.volumeCm3(),
            event.equipment());
    knownVehicleRepository.save(vehicle);
    log.info(
        "[planning] Known vehicle {} ({}) stored, branch {}",
        vehicle.registrationNumber(),
        vehicle.vehicleId(),
        vehicle.homeBranchId());
  }
}
