package com.example.shipmentloading.fleet.config;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.fleet.application.VehicleEventPublisher;
import com.example.shipmentloading.fleet.infrastructure.InMemoryVehicleRepository;
import com.example.shipmentloading.fleet.infrastructure.KafkaVehicleEventPublisher;
import com.example.shipmentloading.fleet.infrastructure.VehicleRepository;
import com.example.shipmentloading.fleet.infrastructure.VehicleService;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class FleetConfiguration {

    @Bean
    public VehicleRepository vehicleRepository() {
        return new InMemoryVehicleRepository();
    }

    @Bean
    public VehicleEventPublisher vehicleEventPublisher(KafkaTemplate<String,String> kafkaTemplate,
                                                       JsonMapper jsonMapper) {
        return new KafkaVehicleEventPublisher(kafkaTemplate, jsonMapper);
    }

    @Bean
    public VehicleService vehicleService(VehicleRepository vehicleRepository,
                                         VehicleEventPublisher vehicleEventPublisher) {
        return new VehicleService(vehicleRepository,vehicleEventPublisher);
    }

    @Bean
    public NewTopic vehicleEventsTopic() {
        return TopicBuilder.name(Topics.FLEET_VEHICLE_EVENTS)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
