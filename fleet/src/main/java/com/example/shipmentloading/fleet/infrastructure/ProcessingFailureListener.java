package com.example.shipmentloading.fleet.infrastructure;

import com.example.shipmentloading.events.EventProcessingFailedEvent;
import com.example.shipmentloading.events.Topics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessingFailureListener {

    private final JsonMapper jsonMapper;

    @KafkaListener(topics = Topics.PLANNING_PROCESSING_FAILURES, groupId = "fleet")
    public void onFailure(ConsumerRecord<String, String> record, Acknowledgment ack) {
        EventProcessingFailedEvent failure = jsonMapper.readValue(record.value(), EventProcessingFailedEvent.class);
        log.warn("[fleet] {} could not process {} {} for vehicle {}: {}",
                failure.failedBy(), failure.causationEventType(), failure.causationEventId(),
                record.key(), failure.reasonMessage());
        ack.acknowledge();
    }
}
