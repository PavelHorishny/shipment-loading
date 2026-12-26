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
    private final VehiclePersistenceMapper mapper;

    @Override
    public void save(Vehicle vehicle) {
        springDataRepository.save(mapper.toEntity(vehicle));
    }

    @Override
    public Optional<Vehicle> findById(UUID id) {
        return springDataRepository.findWithEquipmentById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Vehicle> findByRegistrationNumber(RegistrationNumber registrationNumber) {
        return springDataRepository.findWithEquipmentByRegistrationNumber(registrationNumber.value())
                .map(mapper::toDomain);
    }

    @Override
    public PageResult<Vehicle> findAll(PageQuery query) {
        PageRequest pageRequest = PageRequest.of(query.page(), query.size(), Sort.by("registrationNumber"));
        Page<UUID> idsPage = springDataRepository.findPageOfIds(pageRequest);

        List<Vehicle> items = springDataRepository.findAllWithEquipmentByIdIn(idsPage.getContent()).stream()
                .map(mapper::toDomain)
                .toList();

        return new PageResult<>(items, query.page(), query.size(), idsPage.getTotalElements());
    }
}