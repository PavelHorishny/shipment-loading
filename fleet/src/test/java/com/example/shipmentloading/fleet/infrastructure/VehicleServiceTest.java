package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;
import com.example.shipmentloading.fleet.web.exceptions.VehicleAlreadyExistsException;
import com.example.shipmentloading.fleet.web.exceptions.VehicleNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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
        Vehicle registered = registerVehicle("WX12345");

        Vehicle found = vehicleService.getById(registered.getId());

        assertEquals(registered, found);
    }

    @Test
    void shouldNotRegisterSameRegistrationNumberTwice() {
        registerVehicle("WX12345");

        assertThrows(VehicleAlreadyExistsException.class, () -> registerVehicle("wx 12345"));
    }

    @Test
    void shouldThrowWhenVehicleNotFound() {
        assertThrows(VehicleNotFoundException.class, () -> vehicleService.getById(UUID.randomUUID()));
    }

    private Vehicle registerVehicle(String registrationNumber) {
        return vehicleService.register(
                new RegistrationNumber(registrationNumber),
                new CargoSpace(600, 240, 250, 3500),
                Set.of(),
                "WAW-1");
    }

    @Test
    void shouldPublishEventWhenVehicleRegistered() {
        Vehicle registered = registerVehicle("WX12345");

        assertEquals(List.of(registered), publishedVehicles);
    }

    @Test
    void shouldNotPublishEventWhenRegistrationFails() {
        registerVehicle("WX12345");
        publishedVehicles.clear();

        assertThrows(VehicleAlreadyExistsException.class, () -> registerVehicle("WX12345"));
        assertTrue(publishedVehicles.isEmpty());
    }
}
