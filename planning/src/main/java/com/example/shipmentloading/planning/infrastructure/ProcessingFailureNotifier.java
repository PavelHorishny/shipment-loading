package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.events.EventProcessingFailedEvent;
import com.example.shipmentloading.events.Topics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessingFailureNotifier {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public void notifyFailure(ConsumerRecord<?, ?> record, Exception exception) {
        Throwable cause = exception.getCause() != null ? exception.getCause() : exception;

        String key = record.key() != null ? record.key().toString() : null;
        String json = record.value() instanceof String value ? value : null;

        EventHeader header = tryReadHeader(json);

        EventProcessingFailedEvent failure = new EventProcessingFailedEvent(
                UUID.randomUUID(),
                EventProcessingFailedEvent.TYPE,
                EventProcessingFailedEvent.CURRENT_VERSION,
                Instant.now(),
                header != null ? header.eventId() : null,
                header != null ? header.eventType() : null,
                "planning",
                cause.getClass().getSimpleName(),
                cause.getMessage());

        kafkaTemplate.send(Topics.PLANNING_PROCESSING_FAILURES, key, jsonMapper.writeValueAsString(failure));
        log.warn("[planning] Reported processing failure of {} to sender: {}", key, cause.getMessage());
    }

    private EventHeader tryReadHeader(String json) {
        if (json == null) {
            return null;
        }
        try {
            return jsonMapper.readValue(json, EventHeader.class);
        } catch (Exception e) {
            return null;
        }
    }
}
