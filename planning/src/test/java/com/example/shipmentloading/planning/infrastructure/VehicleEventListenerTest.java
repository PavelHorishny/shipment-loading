package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static com.example.shipmentloading.planning.fixtures.PlanningFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class VehicleEventListenerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    private InMemoryKnownVehicleRepository repository;
    private VehicleEventListener listener;

    @BeforeEach
    void setUp() {
        repository = new InMemoryKnownVehicleRepository();
        VehicleRegisteredHandler handler =
                new VehicleRegisteredHandler(repository, new InMemoryProcessedEventStore());
        listener = new VehicleEventListener(jsonMapper, handler);
    }

    @Test
    void shouldParseJsonAndStoreVehicle() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();
        String json = jsonMapper.writeValueAsString(event);

        listener.onVehicleEvent(record(json));

        assertTrue(repository.findById(event.vehicleId()).isPresent());
    }

    @Test
    void shouldThrowMalformedEventExceptionForBrokenJson() {
        assertThrows(MalformedEventException.class, () -> listener.onVehicleEvent(record("{ not json")));
    }

    @Test
    void shouldIgnoreUnknownEventType() {
        String json = """
                {"eventId":"8f4e1a2b-0000-0000-0000-000000000001","eventType":"VehicleSentToService","version":1}
                """;

        listener.onVehicleEvent(record(json));

        assertEquals(0, repository.count());
    }

    @Test
    void shouldThrowMalformedEventExceptionWhenEventTypeIsMissing() {
        String json = """
                {"eventId":"8f4e1a2b-0000-0000-0000-000000000001","version":1}
                """;

        assertThrows(MalformedEventException.class, () -> listener.onVehicleEvent(record(json)));
    }

    private ConsumerRecord<String, String> record(String value) {
        return new ConsumerRecord<>(Topics.FLEET_VEHICLE_EVENTS, 0, 0L, "some-key", value);
    }
}