package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.Vehicle;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static com.example.shipmentloading.fleet.fixtures.VehicleFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class VehicleEventMapperTest {

    private final VehicleEventMapper mapper = Mappers.getMapper(VehicleEventMapper.class);

    @Test
    void shouldMapVehicleToEvent() {
        Vehicle vehicle = aVehicleWithEquipment(Equipment.TAIL_LIFT, Equipment.ADR);

        VehicleRegisteredEvent event = mapper.toRegisteredEvent(vehicle);

        assertNotNull(event.eventId());
        assertNotNull(event.occurredAt());
        assertEquals(VehicleRegisteredEvent.TYPE, event.eventType());
        assertEquals(VehicleRegisteredEvent.CURRENT_VERSION, event.version());
        assertEquals(vehicle.getId(), event.vehicleId());
        assertEquals(DEFAULT_REGISTRATION, event.registrationNumber());
        assertEquals(DEFAULT_BRANCH, event.homeBranchId());
        assertEquals(List.of("ADR", "TAIL_LIFT"), event.equipment()); // отсортировано!
    }

    @Test
    void eachEventShouldHaveUniqueId() {
        Vehicle vehicle = aVehicle();

        assertNotEquals(mapper.toRegisteredEvent(vehicle).eventId(),
                mapper.toRegisteredEvent(vehicle).eventId());
    }
}
