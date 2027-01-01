package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@RequiredArgsConstructor
public class VehicleRegisteredHandler {

  private final KnownVehicleRepository knownVehicleRepository;
  private final ProcessedEventStore processedEventStore;

  @Transactional
  public void handle(VehicleRegisteredEvent event) {
    validate(event);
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

  private void validate(VehicleRegisteredEvent event) {
    List<String> problems = new ArrayList<>();

    if (event.eventId() == null) {
      problems.add("eventId is missing");
    }
    if (event.vehicleId() == null) {
      problems.add("vehicleId is missing");
    }
    if (StringUtils.isBlank(event.registrationNumber())) {
      problems.add("registrationNumber is missing");
    }
    if (StringUtils.isBlank(event.homeBranchId())) {
      problems.add("homeBranchId is missing");
    }
    if (event.maxPayloadKg() <= 0) {
      problems.add("maxPayloadKg must be positive");
    }
    if (event.volumeCm3() <= 0) {
      problems.add("volumeCm3 must be positive");
    }

    if (!problems.isEmpty()) {
      throw new InvalidEventDataException(event.eventType(), problems);
    }
  }
}
