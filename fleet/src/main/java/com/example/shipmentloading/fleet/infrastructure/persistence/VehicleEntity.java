package com.example.shipmentloading.fleet.infrastructure.persistence;

import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.VehicleStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "vehicles", schema = "fleet")
@Getter
@Setter
@NoArgsConstructor
public class VehicleEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "registration_number", nullable = false, length = 20, unique = true)
    private String registrationNumber;

    @Column(name = "length_cm", nullable = false)
    private int lengthCm;

    @Column(name = "width_cm", nullable = false)
    private int widthCm;

    @Column(name = "height_cm", nullable = false)
    private int heightCm;

    @Column(name = "max_payload_kg", nullable = false)
    private int maxPayloadKg;

    @Column(name = "home_branch_id", nullable = false, length = 25)
    private String homeBranchId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private VehicleStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "vehicle_equipment",
            schema = "fleet",
            joinColumns = @JoinColumn(name = "vehicle_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "equipment", nullable = false, length = 20)
    private Set<Equipment> equipment = new HashSet<>();
}