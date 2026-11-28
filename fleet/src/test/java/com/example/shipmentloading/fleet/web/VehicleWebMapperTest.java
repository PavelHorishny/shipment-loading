package com.example.shipmentloading.fleet.web;

import com.example.shipmentloading.fleet.application.RegisterVehicleCommand;
import com.example.shipmentloading.fleet.domain.Equipment;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static com.example.shipmentloading.fleet.fixtures.VehicleFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class VehicleWebMapperTest {

    private final VehicleWebMapper mapper = Mappers.getMapper(VehicleWebMapper.class);

    @Test
    void shouldMapRequestToCommand() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "wx 12345", 600, 240, 250, 3500, Set.of(Equipment.ADR), "WAW-1");

        RegisterVehicleCommand command = mapper.toCommand(request);

        assertEquals("WX12345", command.registrationNumber().value());
        assertEquals(600, command.cargoSpace().lengthCm());
        assertEquals(240, command.cargoSpace().widthCm());
        assertEquals(250, command.cargoSpace().heightCm());
        assertEquals(3500, command.cargoSpace().maxPayloadKg());
        assertEquals(Set.of(Equipment.ADR), command.equipment());
        assertEquals("WAW-1", command.homeBranchId());
    }

    @Test
    void shouldRejectInvalidRequest() {
        RegisterVehicleRequest request = new RegisterVehicleRequest(
                "WX12345", 600, 240, 250, 0, Set.of(), "WAW-1");

        assertThrows(IllegalArgumentException.class, () -> mapper.toCommand(request));
    }

    @Test
    void shouldMapVehicleToResponse() {
        VehicleResponse response = mapper.toResponse(aVehicle());

        assertEquals(DEFAULT_REGISTRATION, response.registrationNumber());
        assertEquals(36_000_000L, response.volumeCm3());
        assertEquals(DEFAULT_BRANCH, response.homeBranchId());
    }
}
