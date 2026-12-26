package com.example.shipmentloading;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.application.ProcessedEventStore;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class VehicleRegisteredHandlerIT {

    @Autowired
    private VehicleRegisteredHandler handler;

    @Autowired
    private KnownVehicleRepository knownVehicleRepository;

    @MockitoSpyBean
    private ProcessedEventStore processedEventStore;

    @Test
    void shouldStoreVehicleAndMarkEventAsProcessed() {
        VehicleRegisteredEvent event = anEvent("WA12345");

        handler.handle(event);

        assertTrue(knownVehicleRepository.findById(event.vehicleId()).isPresent());
        assertTrue(processedEventStore.isProcessed(event.eventId()));
    }

    @Test
    void shouldRollbackMarkWhenSavingVehicleFails() {
        VehicleRegisteredEvent event = anEvent("X".repeat(21));

        assertThrows(RuntimeException.class, () -> handler.handle(event));

        assertFalse(processedEventStore.isProcessed(event.eventId()));
        assertTrue(knownVehicleRepository.findById(event.vehicleId()).isEmpty());
    }

    @Test
    void sameEventHandledTwiceShouldBeStoredOnce() {
        VehicleRegisteredEvent event = anEvent("WA54321");

        handler.handle(event);
        assertDoesNotThrow(() -> handler.handle(event));

        assertTrue(knownVehicleRepository.findById(event.vehicleId()).isPresent());
    }

    @Test
    void duplicateDetectedByPrimaryKeyShouldBeSkippedAndRolledBack() {
        VehicleRegisteredEvent event = anEvent("WA77777");

        processedEventStore.markAsProcessed(event.eventId());

        doReturn(false).when(processedEventStore).isProcessed(event.eventId());

        assertDoesNotThrow(() -> handler.handle(event));

        assertTrue(knownVehicleRepository.findById(event.vehicleId()).isEmpty());
    }

    private VehicleRegisteredEvent anEvent(String registrationNumber) {
        return new VehicleRegisteredEvent(
                UUID.randomUUID(),
                VehicleRegisteredEvent.TYPE,
                VehicleRegisteredEvent.CURRENT_VERSION,
                Instant.now(),
                UUID.randomUUID(),
                registrationNumber,
                "WAW-01",
                3500,
                20_000_000L,
                List.of("LIFT"));
    }
}