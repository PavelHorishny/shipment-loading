package com.example.shipmentloading.fleet.infrastructure.persistence;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.application.VehicleRepository;
import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaVehicleRepository implements VehicleRepository {

    private final SpringDataVehicleRepository springDataRepository;

    @Override
    public void save(Vehicle vehicle) {
        springDataRepository.save(toEntity(vehicle));
    }

    @Override
    public Optional<Vehicle> findById(UUID id) {
        return springDataRepository.findWithEquipmentById(id).map(this::toDomain);
    }

    @Override
    public Optional<Vehicle> findByRegistrationNumber(RegistrationNumber registrationNumber) {
        return springDataRepository.findWithEquipmentByRegistrationNumber(registrationNumber.value())
                .map(this::toDomain);
    }

    @Override
    public PageResult<Vehicle> findAll(PageQuery query) {
        PageRequest pageRequest = PageRequest.of(query.page(), query.size(), Sort.by("registrationNumber"));
        Page<UUID> idsPage = springDataRepository.findPageOfIds(pageRequest);

        List<Vehicle> items = springDataRepository.findAllWithEquipmentByIdIn(idsPage.getContent()).stream()
                .map(this::toDomain)
                .toList();

        return new PageResult<>(items, query.page(), query.size(), idsPage.getTotalElements());
    }

    //TODO switch to mapstruct
    private VehicleEntity toEntity(Vehicle vehicle) {
        VehicleEntity entity = new VehicleEntity();
        entity.setId(vehicle.getId());
        entity.setRegistrationNumber(vehicle.getRegistrationNumber().value());
        entity.setLengthCm(vehicle.getCargoSpace().lengthCm());
        entity.setWidthCm(vehicle.getCargoSpace().widthCm());
        entity.setHeightCm(vehicle.getCargoSpace().heightCm());
        entity.setMaxPayloadKg(vehicle.getCargoSpace().maxPayloadKg());
        entity.setHomeBranchId(vehicle.getHomeBranchId());
        entity.setStatus(vehicle.getStatus());
        entity.setEquipment(new HashSet<>(vehicle.getEquipment()));
        return entity;
    }

    private Vehicle toDomain(VehicleEntity entity) {
        return Vehicle.restore(
                entity.getId(),
                new RegistrationNumber(entity.getRegistrationNumber()),
                new CargoSpace(entity.getLengthCm(), entity.getWidthCm(), entity.getHeightCm(), entity.getMaxPayloadKg()),
                entity.getEquipment(),
                entity.getHomeBranchId(),
                entity.getStatus());
    }
}