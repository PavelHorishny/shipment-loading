package com.example.shipmentloading.fleet.fixtures;

import com.example.shipmentloading.fleet.application.RegisterVehicleCommand;
import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class VehicleFixtures {

    public static final String DEFAULT_REGISTRATION = "WX12345";
    public static final String DEFAULT_BRANCH = "WAW-1";

    private VehicleFixtures() {
    }

    public static RegistrationNumber aRegistrationNumber() {
        return new RegistrationNumber(DEFAULT_REGISTRATION);
    }

    public static CargoSpace aCargoSpace() {
        return new CargoSpace(600, 240, 250, 3500);
    }

    public static Vehicle aVehicle() {
        return Vehicle.register(aRegistrationNumber(), aCargoSpace(), Set.of(Equipment.TAIL_LIFT), DEFAULT_BRANCH);
    }

    public static Vehicle aVehicleWithRegistration(String registrationNumber) {
        return Vehicle.register(new RegistrationNumber(registrationNumber), aCargoSpace(), Set.of(), DEFAULT_BRANCH);
    }

    public static Vehicle aVehicleWithEquipment(Equipment... equipment) {
        return Vehicle.register(aRegistrationNumber(), aCargoSpace(), Set.of(equipment), DEFAULT_BRANCH);
    }

    public static RegisterVehicleCommand aRegisterVehicleCommand() {
        return aRegisterVehicleCommand(DEFAULT_REGISTRATION);
    }

    public static RegisterVehicleCommand aRegisterVehicleCommand(String registrationNumber) {
        return new RegisterVehicleCommand(
                new RegistrationNumber(registrationNumber),
                aCargoSpace(),
                Set.of(),
                DEFAULT_BRANCH);
    }

    public static List<RegisterVehicleCommand> registerVehicleCommands(int count) {
        List<RegisterVehicleCommand> commands = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            commands.add(aRegisterVehicleCommand(String.format("WX%05d", i)));
        }
        return commands;
    }
}
