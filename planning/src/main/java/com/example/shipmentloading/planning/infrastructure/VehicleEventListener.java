package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.events.VehicleRegisteredEvent;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.kafka.support.Acknowledgment;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VehicleEventListener {

    private final JsonMapper jsonMapper;
    private final VehicleRegisteredHandler vehicleRegisteredHandler;

    @KafkaListener(topics = Topics.FLEET_VEHICLE_EVENTS,groupId = "planning")
    public void onVehicleEvent(ConsumerRecord<String,String> record, Acknowledgment ack){
        log.info("[planning] Received partition={} offset={} key={}",
                record.partition(), record.offset(), record.key());

        String eventType = readEventType(record.value());
        if(!VehicleRegisteredEvent.TYPE.equals(eventType)){
            log.info("[planning] Ignoring event of type {}", eventType);
            commit(record,ack);
            return;
        }
        VehicleRegisteredEvent event = parse(record.value(), VehicleRegisteredEvent.class);
        if(event.version() > VehicleRegisteredEvent.CURRENT_VERSION) {
            throw new UnsupportedEventVersionException(event.eventType(),event.version());
        }
        validate(event);
        vehicleRegisteredHandler.handle(event);
        commit(record,ack);
    }

    private void commit(ConsumerRecord<String,String> record, Acknowledgment ack){
        ack.acknowledge();
        log.info("[planning] Committed partition={} offset={}", record.partition(), record.offset());

    }
    private String readEventType(String json){
        String eventType = parse(json, EventHeader.class).eventType();
        if(eventType == null || eventType.isBlank()){
            throw new MalformedEventException("Event has no eventType");
        }
        return eventType;
    }
    private <T> T parse(String json, Class <T> type){
        try {
            return jsonMapper.readValue(json, type);
        } catch (JacksonException e) {
            throw new MalformedEventException("Cannot parse " + type.getSimpleName(), e);
        }
    }

        private void validate(VehicleRegisteredEvent event) {
                List<String> problems = new ArrayList<>();

                       if (event.eventId() == null) {
                        problems.add("eventId is missing");
                   }
                if (event.vehicleId() == null) {
                        problems.add("vehicleId is missing");
                    }
                if (isBlank(event.registrationNumber())) {
                        problems.add("registrationNumber is missing");
                    }
                if (isBlank(event.homeBranchId())) {
                        problems.add("homeBranchId is missing");
                    }
                if (event.maxPayloadKg() <= 0) {
                        problems.add("maxPayloadKg must be positive");
                    }
                if (event.volumeCm3() <= 0) {
                        problems.add("volumeCm3 must be positive");
                    }

                        if (!problems.isEmpty()) {
                        throw new InvalidEventDataException(event.eventType(), problems);
                    }
           }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
