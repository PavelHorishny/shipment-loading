package com.example.shipmentloading;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.fleet.web.VehicleResponse;
import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import com.example.shipmentloading.planning.domain.KnownVehicle;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.kafka.KafkaContainer;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class VehicleFlowIT {

    private static final Duration WAIT = Duration.ofSeconds(15);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaContainer kafka;

    @MockitoSpyBean
    private KnownVehicleRepository knownVehicleRepository;

    @MockitoSpyBean
    private VehicleRegisteredHandler vehicleRegisteredHandler;


    @Test
    void vehicleRegisteredViaRestShouldReachPlanning() throws Exception {
        String request = """
                {
                  "registrationNumber": "IT10001",
                  "lengthCm": 600, "widthCm": 240, "heightCm": 250,
                  "maxPayloadKg": 3500,
                  "equipment": ["ADR"],
                  "homeBranchId": "WAW-1"
                }
                """;

        String responseBody = mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        UUID vehicleId = jsonMapper.readValue(responseBody, VehicleResponse.class).id();

        await().atMost(WAIT).untilAsserted(() -> {
            KnownVehicle known = knownVehicleRepository.findById(vehicleId).orElseThrow();
            assertEquals("IT10001", known.registrationNumber());
            assertEquals(List.of("ADR"), known.equipment());
        });
    }


    @Test
    void duplicateEventShouldBeProcessedOnce() throws Exception {
        String key = UUID.randomUUID().toString();
        VehicleRegisteredEvent event = anEvent(UUID.randomUUID(), "IT20001");
        VehicleRegisteredEvent marker = anEvent(UUID.randomUUID(), "IT20002");
        String eventJson = toJson(event);

        send(key, toJson(event));
        send(key, toJson(event));
        send(key, toJson(marker));

        await().atMost(WAIT).until(() -> knownVehicleRepository.findById(marker.vehicleId()).isPresent());

        verify(knownVehicleRepository, times(1))
                .save(argThat(vehicle -> vehicle.vehicleId().equals(event.vehicleId())));

        assertTrue(readDlt().stream().noneMatch(record -> eventJson.equals(record.value())),"duplicate event must not go to DLT");
    }



    @Test
    void malformedMessageShouldGoToDltAndNotBlockPartition() throws Exception {
        String key = UUID.randomUUID().toString();
        String poison = "not a json " + UUID.randomUUID();
        VehicleRegisteredEvent next = anEvent(UUID.randomUUID(), "IT30001");

        send(key, poison);
        send(key, toJson(next));

        await().atMost(WAIT).until(() -> knownVehicleRepository.findById(next.vehicleId()).isPresent());

        await().atMost(WAIT).untilAsserted(() -> {
            ConsumerRecord<String, String> dead = readDlt().stream()
                    .filter(record -> poison.equals(record.value()))
                    .findFirst()
                    .orElseThrow();
            String cause = new String(dead.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_CAUSE_FQCN).value());
            assertTrue(cause.endsWith("MalformedEventException"));
        });
    }


    @Test
    void unknownEventTypeShouldBeIgnored() throws Exception {
        String key = UUID.randomUUID().toString();
        String unknown = """
                {"eventId":"%s","eventType":"VehicleSentToService","version":1}
                """.formatted(UUID.randomUUID()).strip();
        VehicleRegisteredEvent marker = anEvent(UUID.randomUUID(), "IT40001");

        send(key, unknown);
        send(key, toJson(marker));

        await().atMost(WAIT).until(() -> knownVehicleRepository.findById(marker.vehicleId()).isPresent());

        assertTrue(readDlt().stream().noneMatch(record -> unknown.equals(record.value())));
    }


    private VehicleRegisteredEvent anEvent(UUID vehicleId, String registrationNumber) {
        return new VehicleRegisteredEvent(
                UUID.randomUUID(),
                VehicleRegisteredEvent.TYPE,
                VehicleRegisteredEvent.CURRENT_VERSION,
                Instant.now(),
                vehicleId,
                registrationNumber,
                "WAW-1",
                3500,
                36_000_000L,
                List.of());
    }

    private String toJson(VehicleRegisteredEvent event) {
        return jsonMapper.writeValueAsString(event);
    }

    private void send(String key, String value) throws Exception {
        kafkaTemplate.send(Topics.FLEET_VEHICLE_EVENTS, key, value).get(5, TimeUnit.SECONDS);
    }

    private List<ConsumerRecord<String, String>> readDlt() {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            List<TopicPartition> partitions = consumer.partitionsFor(Topics.FLEET_VEHICLE_EVENTS_DLT).stream()
                    .map(info -> new TopicPartition(info.topic(), info.partition()))
                    .toList();
            consumer.assign(partitions);
            consumer.seekToBeginning(partitions);

            List<ConsumerRecord<String, String>> records = new ArrayList<>();
            consumer.poll(Duration.ofSeconds(2)).forEach(records::add);
            return records;
        }
    }

    @Test
    void invalidEventShouldGoToDltWithoutRetries() throws Exception {
        String key = UUID.randomUUID().toString();
        VehicleRegisteredEvent invalid = anEvent(null, "IT50001");
        VehicleRegisteredEvent marker = anEvent(UUID.randomUUID(), "IT50002");
        String invalidJson = toJson(invalid);

        send(key, invalidJson);
        send(key, toJson(marker));

        await().atMost(WAIT).until(() -> knownVehicleRepository.findById(marker.vehicleId()).isPresent());

        verify(vehicleRegisteredHandler, times(1))
                .handle(argThat(event -> event.eventId().equals(invalid.eventId())));

        await().atMost(WAIT).untilAsserted(() -> {
            ConsumerRecord<String, String> dead = readDlt().stream()
                    .filter(record -> invalidJson.equals(record.value()))
                    .findFirst()
                    .orElseThrow();
            String cause = new String(dead.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_CAUSE_FQCN).value());
            assertTrue(cause.endsWith("InvalidEventDataException"));
        });
    }
}