package com.example.shipmentloading;

import com.example.shipmentloading.planning.domain.KnownVehicle;
import com.example.shipmentloading.planning.infrastructure.persistence.JpaKnownVehicleRepository;
import com.example.shipmentloading.planning.infrastructure.persistence.KnownVehiclePersistenceMapper;
import com.example.shipmentloading.planning.infrastructure.persistence.SpringDataKnownVehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class JpaKnownVehicleRepositoryIT {

    @Autowired
    private SpringDataKnownVehicleRepository springDataRepository;

    @Autowired
    private TestEntityManager entityManager;

    private JpaKnownVehicleRepository repository;

    @BeforeEach
    void setUp() {
    repository = new JpaKnownVehicleRepository(springDataRepository, Mappers.getMapper(KnownVehiclePersistenceMapper.class));
    }

    @Test
    void shouldSaveAndLoadVehicleWithEquipment() {
        UUID vehicleId = UUID.randomUUID();
        KnownVehicle vehicle = new KnownVehicle(
                vehicleId, "WA12345", "WAW-01", 3500, 20_000_000L, List.of("LIFT", "COOLING"));

        repository.save(vehicle);
        entityManager.flush();
        entityManager.clear();

        KnownVehicle loaded = repository.findById(vehicleId).orElseThrow();

        assertThat(loaded.registrationNumber()).isEqualTo("WA12345");
        assertThat(loaded.homeBranchId()).isEqualTo("WAW-01");
        assertThat(loaded.maxPayloadKg()).isEqualTo(3500);
        assertThat(loaded.volumeCm3()).isEqualTo(20_000_000L);
        assertThat(loaded.equipment()).containsExactlyInAnyOrder("LIFT", "COOLING");
    }

    @Test
    void shouldReturnEmptyWhenVehicleNotFound() {
        assertThat(repository.findById(UUID.randomUUID())).isEmpty();
    }
}