package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.domain.Vehicle;
import com.example.shipmentloading.fleet.web.exceptions.VehicleAlreadyExistsException;
import com.example.shipmentloading.fleet.web.exceptions.VehicleNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.example.shipmentloading.fleet.fixtures.VehicleFixtures.*;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class VehicleServiceTest {

    private VehicleService vehicleService;
    private List<Vehicle> publishedVehicles;


    @BeforeEach
    void setUp() {
        publishedVehicles = new ArrayList<>();
        vehicleService = new VehicleService(new InMemoryVehicleRepository(), publishedVehicles::add);
    }

    @Test
    void shouldRegisterAndFindVehicle() {
        Vehicle registered = vehicleService.register(aRegisterVehicleCommand());
        Vehicle found = vehicleService.getById(registered.getId());

        assertEquals(registered, found);
    }

    @Test
    void shouldNotRegisterSameRegistrationNumberTwice() {
        vehicleService.register(aRegisterVehicleCommand());

        assertThrows(VehicleAlreadyExistsException.class, () -> vehicleService.register(aRegisterVehicleCommand("wx 12345")));
    }

    @Test
    void shouldThrowWhenVehicleNotFound() {
        assertThrows(VehicleNotFoundException.class, () -> vehicleService.getById(UUID.randomUUID()));
    }



    @Test
    void shouldPublishEventWhenVehicleRegistered() {
        Vehicle registered = vehicleService.register(aRegisterVehicleCommand("WX12345"));

        assertEquals(List.of(registered), publishedVehicles);
    }

    @Test
    void shouldNotPublishEventWhenRegistrationFails() {
        vehicleService.register(aRegisterVehicleCommand("WX12345"));
        publishedVehicles.clear();

        assertThrows(VehicleAlreadyExistsException.class, () -> vehicleService.register(aRegisterVehicleCommand("WX12345")));
        assertTrue(publishedVehicles.isEmpty());
    }

    @Test
    void shouldReturnFirstPage() {
        registerVehicleCommands(5).forEach(vehicleService::register);

        PageResult<Vehicle> page = vehicleService.getAll(new PageQuery(0, 2));

        assertEquals(2, page.items().size());
        assertEquals(5, page.totalElements());
        assertEquals(3, page.totalPages());
        assertEquals("WX00001", page.items().get(0).getRegistrationNumber().value());
    }

    @Test
    void lastPageShouldContainRemainingVehicles() {
        registerVehicleCommands(5).forEach(vehicleService::register);

        PageResult<Vehicle> page = vehicleService.getAll(new PageQuery(2, 2));

        assertEquals(1, page.items().size());
        assertEquals("WX00005", page.items().get(0).getRegistrationNumber().value());
    }

    @Test
    void pageAfterLastShouldBeEmpty() {
        registerVehicleCommands(5).forEach(vehicleService::register);

        PageResult<Vehicle> page = vehicleService.getAll(new PageQuery(10, 2));

        assertTrue(page.items().isEmpty());
        assertEquals(5, page.totalElements());
    }
}
