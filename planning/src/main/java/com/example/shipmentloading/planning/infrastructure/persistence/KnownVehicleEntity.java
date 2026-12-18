package com.example.shipmentloading.planning.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "known_vehicles", schema = "planning")
@Getter
@Setter
@NoArgsConstructor
public class KnownVehicleEntity {

    @Id
    @Column(name = "vehicle_id")
    private UUID vehicleId;

    @Column(name = "registration_number", nullable = false, length = 20)
    private String registrationNumber;

    @Column(name = "home_branch_id", nullable = false, length = 25)
    private String homeBranchId;

    @Column(name = "max_payload_kg", nullable = false)
    private int maxPayloadKg;

    @Column(name = "volume_cm3", nullable = false)
    private long volumeCm3;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "known_vehicle_equipment",
            schema = "planning",
            joinColumns = @JoinColumn(name = "vehicle_id"))
    @Column(name = "equipment", nullable = false, length = 50)
    private Set<String> equipment = new HashSet<>();
}
