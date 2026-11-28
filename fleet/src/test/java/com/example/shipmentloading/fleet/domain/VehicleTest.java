package com.example.shipmentloading.fleet.domain;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static com.example.shipmentloading.fleet.fixtures.VehicleFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {


    @Test
    void newVehicleShouldBeAvailable() {
        Vehicle vehicle = aVehicle();

        assertEquals(VehicleStatus.AVAILABLE, vehicle.getStatus());
        assertTrue(vehicle.canAcceptShipments());
    }

    @Test
    void vehicleOnRouteShouldNotAcceptShipments() {
        Vehicle vehicle = aVehicle();
        vehicle.startLoading();
        vehicle.depart();

        assertFalse(vehicle.canAcceptShipments());
    }

    @Test
    void shouldNotDepartWithoutLoading() {
        Vehicle vehicle = aVehicle();

        assertThrows(IllegalStateException.class, vehicle::depart);
    }

    @Test
    void equipmentShouldNotChangeWhenOriginalSetChanges() {
        Set<Equipment> equipment = new HashSet<>(Set.of(Equipment.ADR));
        Vehicle vehicle = Vehicle.register(aRegistrationNumber(), aCargoSpace(), equipment, DEFAULT_BRANCH);

        equipment.add(Equipment.REFRIGERATOR);

        assertFalse(vehicle.hasEquipment(Equipment.REFRIGERATOR));
    }

    @Test
    void equipmentShouldNotBeModifiableFromOutside() {
        Vehicle vehicle = aVehicle();

        assertThrows(UnsupportedOperationException.class,
                () -> vehicle.getEquipment().add(Equipment.ADR));
    }

    @Test
    void shouldHaveRequestedEquipment() {
        Vehicle vehicle = aVehicleWithEquipment(Equipment.ADR, Equipment.REFRIGERATOR);

        assertTrue(vehicle.hasEquipment(Equipment.ADR));
        assertTrue(vehicle.hasEquipment(Equipment.REFRIGERATOR));
        assertFalse(vehicle.hasEquipment(Equipment.TAIL_LIFT));
    }
}
