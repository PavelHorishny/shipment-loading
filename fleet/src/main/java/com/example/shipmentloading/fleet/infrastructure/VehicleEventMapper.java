package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        imports = {UUID.class, Instant.class, VehicleRegisteredEvent.class})
public interface VehicleEventMapper {

    @Mapping(target = "eventId", expression = "java(UUID.randomUUID())")
    @Mapping(target = "eventType", constant = VehicleRegisteredEvent.TYPE)
    @Mapping(target = "version", expression = "java(VehicleRegisteredEvent.CURRENT_VERSION)")
    @Mapping(target = "occurredAt", expression = "java(Instant.now())")
    @Mapping(target = "vehicleId", source = "id")
    @Mapping(target = "registrationNumber", source = "registrationNumber.value")
    @Mapping(target = "maxPayloadKg", source = "cargoSpace.maxPayloadKg")
    @Mapping(target = "volumeCm3", expression = "java(vehicle.getCargoSpace().volumeCm3())")
    VehicleRegisteredEvent toRegisteredEvent(Vehicle vehicle);

    default List<String> toEquipmentNames(Set<Equipment> equipment) {
        return equipment.stream()
                .map(Enum::name)
                .sorted()
                .toList();
    }
}
