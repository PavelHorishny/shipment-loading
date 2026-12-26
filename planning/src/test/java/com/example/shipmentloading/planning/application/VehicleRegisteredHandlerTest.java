package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import com.example.shipmentloading.planning.infrastructure.InMemoryKnownVehicleRepository;
import com.example.shipmentloading.planning.infrastructure.InMemoryProcessedEventStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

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
        handler = new VehicleRegisteredHandler(repository, processedEventStore, TransactionOperations.withoutTransaction());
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
        handler.handle(event); // повторная доставка — at-least-once

        assertEquals(1, repository.count());
    }


    @Test
    void duplicateShouldNotCallSaveAgain() {
        KnownVehicleRepository spyRepository = spy(new InMemoryKnownVehicleRepository());
        VehicleRegisteredHandler handlerWithSpy = new VehicleRegisteredHandler(spyRepository, processedEventStore,TransactionOperations.withoutTransaction());
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();

        handlerWithSpy.handle(event);
        handlerWithSpy.handle(event);

        verify(spyRepository, times(1)).save(any());
    }
}