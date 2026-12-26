package com.example.shipmentloading;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.domain.*;
import com.example.shipmentloading.fleet.infrastructure.persistence.JpaVehicleRepository;
import com.example.shipmentloading.fleet.infrastructure.persistence.SpringDataVehicleRepository;
import com.example.shipmentloading.fleet.infrastructure.persistence.VehiclePersistenceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class JpaVehicleRepositoryIT {

    @Autowired
    private SpringDataVehicleRepository springDataRepository;

    @Autowired
    private TestEntityManager entityManager;

    private JpaVehicleRepository repository;

    @BeforeEach
    void setUp() {
    repository = new JpaVehicleRepository(springDataRepository, Mappers.getMapper(VehiclePersistenceMapper.class));
    }

    @Test
    void shouldSaveAndLoadVehicleWithStatusAndEquipment() {
        Vehicle vehicle = aVehicle("WA1234");
        vehicle.startLoading();                       // статус LOADING, не значение по умолчанию

        repository.save(vehicle);
        entityManager.flush();
        entityManager.clear();

        Vehicle loaded = repository.findById(vehicle.getId()).orElseThrow();

        assertThat(loaded.getRegistrationNumber().value()).isEqualTo("WA1234");
        assertThat(loaded.getCargoSpace()).isEqualTo(new CargoSpace(600, 240, 250, 3500));
        assertThat(loaded.getStatus()).isEqualTo(VehicleStatus.LOADING);
        assertThat(loaded.getEquipment()).containsExactlyInAnyOrder(Equipment.ADR, Equipment.TAIL_LIFT);
    }

    @Test
    void shouldFindByRegistrationNumber() {
        Vehicle vehicle = aVehicle("KR5678");
        repository.save(vehicle);
        entityManager.flush();
        entityManager.clear();

        assertThat(repository.findByRegistrationNumber(new RegistrationNumber("KR5678")))
                .get()
                .extracting(Vehicle::getId)
                .isEqualTo(vehicle.getId());
    }

    @Test
    void findAllShouldReturnPageSortedByRegistrationNumber() {
        repository.save(aVehicle("CC1111"));
        repository.save(aVehicle("AA1111"));
        repository.save(aVehicle("BB1111"));
        entityManager.flush();
        entityManager.clear();

        PageResult<Vehicle> firstPage = repository.findAll(new PageQuery(0, 2));

        assertThat(firstPage.items())
                .extracting(v -> v.getRegistrationNumber().value())
                .containsExactly("AA1111", "BB1111");
        assertThat(firstPage.totalElements()).isEqualTo(3);
        assertThat(firstPage.totalPages()).isEqualTo(2);
    }

    private Vehicle aVehicle(String registrationNumber) {
        return Vehicle.register(
                new RegistrationNumber(registrationNumber),
                new CargoSpace(600, 240, 250, 3500),
                Set.of(Equipment.ADR, Equipment.TAIL_LIFT),
                "WAW-01");
    }
}