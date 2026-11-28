package com.example.shipmentloading.planning.infrastructure;

import com.example.shipmentloading.events.Topics;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class VehicleEventListener {

    @KafkaListener(topics = Topics.FLEET_VEHICLE_EVENTS,groupId = "planning")
    public void onVehicleEvent(ConsumerRecord<String,String> record){
        log.info("[planning] Received from {} partition={} offset={} key={} value={}",
                record.topic(), record.partition(), record.offset(), record.key(), record.value());
    }
}
