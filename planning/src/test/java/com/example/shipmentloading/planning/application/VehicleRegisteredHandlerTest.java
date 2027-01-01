package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import com.example.shipmentloading.planning.infrastructure.InMemoryKnownVehicleRepository;
import com.example.shipmentloading.planning.infrastructure.InMemoryProcessedEventStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.example.shipmentloading.planning.fixtures.PlanningFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VehicleRegisteredHandlerTest {


    private InMemoryKnownVehicleRepository repository;
    private InMemoryProcessedEventStore processedEventStore;
    private VehicleRegisteredHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryKnownVehicleRepository();
        processedEventStore = new InMemoryProcessedEventStore();
        handler = new VehicleRegisteredHandler(repository, processedEventStore);
    }

    @Test
    void shouldStoreKnownVehicle() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();

        handler.handle(event);

        KnownVehicle stored = repository.findById(event.vehicleId()).orElseThrow();
        assertEquals(DEFAULT_REGISTRATION, stored.registrationNumber());
        assertEquals(DEFAULT_BRANCH, stored.homeBranchId());
        assertEquals(3500, stored.maxPayloadKg());
        assertEquals(36_000_000L, stored.volumeCm3());
        assertTrue(processedEventStore.isProcessed(event.eventId()));
    }

    @Test
    void sameEventDeliveredTwiceShouldBeProcessedOnce() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();

        handler.handle(event);
        assertThrows(EventAlreadyProcessedException.class,
                () -> handler.handle(event));
        assertEquals(1, repository.count());
    }


    @Test
    void duplicateShouldNotCallSaveAgain() {
        KnownVehicleRepository spyRepository = spy(new InMemoryKnownVehicleRepository());
        VehicleRegisteredHandler handlerWithSpy = new VehicleRegisteredHandler(spyRepository, processedEventStore);
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();

        handlerWithSpy.handle(event);
        assertThrows(EventAlreadyProcessedException.class,
                () -> handlerWithSpy.handle(event));

        verify(spyRepository, times(1)).save(any());
    }

    @Test
    void shouldRejectEventWithoutVehicleId() {
        VehicleRegisteredEvent event = new VehicleRegisteredEvent(
                UUID.randomUUID(), VehicleRegisteredEvent.TYPE, VehicleRegisteredEvent.CURRENT_VERSION, Instant.now(),
                null, DEFAULT_REGISTRATION, DEFAULT_BRANCH, 3500, 36_000_000L, List.of());

        InvalidEventDataException exception = assertThrows(InvalidEventDataException.class, () -> handler.handle(event));

        assertTrue(exception.getMessage().contains("vehicleId is missing"));
        assertEquals(0, repository.count());
        assertFalse(processedEventStore.isProcessed(event.eventId()));
    }

    @Test
    void shouldReportAllProblemsAtOnce() {
        VehicleRegisteredEvent event = new VehicleRegisteredEvent(
                UUID.randomUUID(),
                VehicleRegisteredEvent.TYPE,
                VehicleRegisteredEvent.CURRENT_VERSION,
                Instant.now(),
                UUID.randomUUID(),
                "WX12345",
                "  ",
                0,
                36_000_000L,
                List.of());


        InvalidEventDataException exception = assertThrows(InvalidEventDataException.class,
                () -> handler.handle(event));

        assertTrue(exception.getMessage().contains("homeBranchId is missing"));
        assertTrue(exception.getMessage().contains("maxPayloadKg must be positive"));
    }
}