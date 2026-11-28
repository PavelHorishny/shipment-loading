package com.example.shipmentloading.fleet.application;

import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;

import java.util.Set;

public record RegisterVehicleCommand(
        RegistrationNumber registrationNumber,
        CargoSpace cargoSpace,
        Set<Equipment> equipment,
        String homeBranchId
) {
}