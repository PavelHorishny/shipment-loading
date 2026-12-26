package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.transaction.support.TransactionOperations;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.example.shipmentloading.planning.fixtures.PlanningFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleEventListenerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    private InMemoryKnownVehicleRepository repository;
    private VehicleEventListener listener;
    private Acknowledgment ack;

    @BeforeEach
    void setUp() {
        repository = new InMemoryKnownVehicleRepository();
        VehicleRegisteredHandler handler =
                new VehicleRegisteredHandler(repository, new InMemoryProcessedEventStore(), TransactionOperations.withoutTransaction());
        listener = new VehicleEventListener(jsonMapper, handler);
        ack = mock(Acknowledgment.class);
    }

    @Test
    void shouldParseJsonAndStoreVehicle() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();
        String json = jsonMapper.writeValueAsString(event);

        listener.onVehicleEvent(record(json),ack);

        assertTrue(repository.findById(event.vehicleId()).isPresent());
        verify(ack).acknowledge();
    }

    @Test
    void shouldThrowMalformedEventExceptionForBrokenJson() {
        assertThrows(MalformedEventException.class, () -> listener.onVehicleEvent(record("{ not json"),ack));
        verify(ack,never()).acknowledge();
    }
//TODO remove long strings replace with fixture
    @Test
    void shouldIgnoreUnknownEventType() {
        String json = """
                {"eventId":"8f4e1a2b-0000-0000-0000-000000000001","eventType":"VehicleSentToService","version":1}
                """;

        listener.onVehicleEvent(record(json),ack);

        assertEquals(0, repository.count());
        verify(ack).acknowledge();
    }

    @Test
    void shouldThrowMalformedEventExceptionWhenEventTypeIsMissing() {
        String json = """
                {"eventId":"8f4e1a2b-0000-0000-0000-000000000001","version":1}
                """;

        assertThrows(MalformedEventException.class, () -> listener.onVehicleEvent(record(json),ack));
        verify(ack,never()).acknowledge();
    }

    @Test
    void duplicateShouldAlsoBeAcknowledged() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();
        String json = jsonMapper.writeValueAsString(event);

        listener.onVehicleEvent(record(json), ack);
        listener.onVehicleEvent(record(json), ack);        // тот же eventId

        assertEquals(1, repository.count());
        verify(ack, times(2)).acknowledge();               // оба раза подтвердили
    }

    @RepeatedTest(100)
    void sameEventDeliveredConcurrentlyShouldBeProcessedOnce() throws Exception {
        // свой набор: репозиторий-шпион, чтобы посчитать вызовы save
        KnownVehicleRepository spyRepository = spy(new InMemoryKnownVehicleRepository());
        VehicleRegisteredHandler handler =
                new VehicleRegisteredHandler(spyRepository, new InMemoryProcessedEventStore(), TransactionOperations.withoutTransaction());
        VehicleEventListener concurrentListener = new VehicleEventListener(jsonMapper, handler);

        String json = jsonMapper.writeValueAsString(aVehicleRegisteredEvent());

        // потокобезопасный счётчик подтверждений
        AtomicInteger ackCount = new AtomicInteger();
        Acknowledgment countingAck = ackCount::incrementAndGet;

        CountDownLatch ready = new CountDownLatch(2);   // "оба потока на старте"
        CountDownLatch start = new CountDownLatch(1);   // "СТАРТ!"
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<Void> delivery = () -> {
                ready.countDown();      // я на старте
                start.await();          // жду общий сигнал
                concurrentListener.onVehicleEvent(record(json), countingAck);
                return null;
            };

            Future<Void> first = executor.submit(delivery);
            Future<Void> second = executor.submit(delivery);

            ready.await();              // ждём, пока оба потока встанут на старт
            start.countDown();          // отпускаем обоих одновременно

            first.get(5, TimeUnit.SECONDS);    // ждём завершения; если поток упал — тест упадёт
            second.get(5, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        verify(spyRepository, times(1)).save(any());   // сохранили ровно один раз
        assertEquals(2, ackCount.get());               // но подтвердили обе доставки
    }

    @Test
    void shouldRejectUnsupportedEventVersion() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();
        String json = jsonMapper.writeValueAsString(event).replace("\"version\":1", "\"version\":2");

        assertThrows(UnsupportedEventVersionException.class, () -> listener.onVehicleEvent(record(json), ack));
        verify(ack, never()).acknowledge();
    }

    private ConsumerRecord<String, String> record(String value) {
        return new ConsumerRecord<>(Topics.FLEET_VEHICLE_EVENTS, 0, 0L, "some-key", value);
    }

    @Test
    void shouldRejectEventWithoutVehicleId() {
        VehicleRegisteredEvent event = aVehicleRegisteredEvent();
        String json = jsonMapper.writeValueAsString(event)
                .replace("\"" + event.vehicleId() + "\"", "null");

        InvalidEventDataException exception = assertThrows(InvalidEventDataException.class,
                () -> listener.onVehicleEvent(record(json), ack));

        assertTrue(exception.getMessage().contains("vehicleId is missing"));
        assertEquals(0, repository.count());
        verify(ack, never()).acknowledge();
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
        String json = jsonMapper.writeValueAsString(event);

        InvalidEventDataException exception = assertThrows(InvalidEventDataException.class,
                () -> listener.onVehicleEvent(record(json), ack));

        assertTrue(exception.getMessage().contains("homeBranchId is missing"));
        assertTrue(exception.getMessage().contains("maxPayloadKg must be positive"));
    }


}