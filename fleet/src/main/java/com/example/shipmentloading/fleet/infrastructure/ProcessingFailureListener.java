package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.events.EventProcessingFailedEvent;
import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.fleet.application.ProcessingFailuresRepository;
import com.example.shipmentloading.fleet.domain.ProcessingFailure;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessingFailureListener {

    private final JsonMapper jsonMapper;
    private final ProcessingFailuresRepository processingFailuresRepository;

    @KafkaListener(topics = Topics.PLANNING_PROCESSING_FAILURES, groupId = "fleet")
    public void onFailure(ConsumerRecord<String, String> record, Acknowledgment ack) {
        EventProcessingFailedEvent event = jsonMapper.readValue(record.value(), EventProcessingFailedEvent.class);

        ProcessingFailure failure = new ProcessingFailure(
                event.eventId(),
                event.causationEventId(),
                event.causationEventType(),
                record.key(),
                event.failedBy(),
                event.reasonCode(),
                event.reasonMessage(),
                event.occurredAt(),
                Instant.now());

        processingFailuresRepository.save(failure);

        log.warn("[fleet] {} could not process {} {} for vehicle {}: {}",
                event.failedBy(), event.causationEventType(), event.causationEventId(),
                record.key(), event.reasonMessage());
        ack.acknowledge();
    }
}
