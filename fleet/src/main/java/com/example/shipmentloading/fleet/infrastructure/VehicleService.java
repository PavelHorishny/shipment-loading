package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.application.RegisterVehicleCommand;
import com.example.shipmentloading.fleet.application.VehicleEventPublisher;
import com.example.shipmentloading.fleet.domain.Vehicle;
import com.example.shipmentloading.fleet.web.exceptions.VehicleAlreadyExistsException;
import com.example.shipmentloading.fleet.web.exceptions.VehicleNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleEventPublisher vehicleEventPublisher;

    public Vehicle register(RegisterVehicleCommand command) {
        if (vehicleRepository.findByRegistrationNumber(command.registrationNumber()).isPresent()) {
            throw new VehicleAlreadyExistsException(command.registrationNumber());
        }

        Vehicle vehicle = Vehicle.register(
                command.registrationNumber(),
                command.cargoSpace(),
                command.equipment(),
                command.homeBranchId());
        vehicleRepository.save(vehicle);
        vehicleEventPublisher.publishVehicleRegistered(vehicle);
        return vehicle;
    }

    public Vehicle getById(UUID id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    public PageResult<Vehicle> getAll(PageQuery query) {
        return vehicleRepository.findAll(query);
    }
}
