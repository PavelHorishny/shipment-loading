package com.example.shipmentloading.fleet.application;

import com.example.shipmentloading.fleet.domain.Vehicle;

public interface VehicleEventPublisher {
    void publishVehicleRegistered(Vehicle vehicle);
}
