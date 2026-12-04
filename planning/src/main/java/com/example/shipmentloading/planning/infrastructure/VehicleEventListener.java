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

@Slf4j
@Component
@RequiredArgsConstructor
public class VehicleEventListener {

    private final JsonMapper jsonMapper;
    private final VehicleRegisteredHandler vehicleRegisteredHandler;

    @KafkaListener(topics = Topics.FLEET_VEHICLE_EVENTS,groupId = "planning")
    public void onVehicleEvent(ConsumerRecord<String,String> record){
        log.info("[planning] Received partition={} offset={} key={}",
                record.partition(), record.offset(), record.key());

        String eventType = readEVentType(record.value());
        if(!VehicleRegisteredEvent.TYPE.equals(eventType)){
            log.info("[planning] Ignoring event of type {}", eventType);
            return;
        }
        VehicleRegisteredEvent event = parse(record.value(), VehicleRegisteredEvent.class);
        vehicleRegisteredHandler.handle(event);
    }

    private String readEVentType(String json){
        String eventType = parse(json, EventHeader.class).eventType();
        if(eventType == null || eventType.isBlank()){
            throw new MalformedEventException("Event has no eventType", null);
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
}
