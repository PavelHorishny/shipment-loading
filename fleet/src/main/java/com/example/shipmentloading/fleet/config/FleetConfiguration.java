package com.example.shipmentloading.fleet.config;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.fleet.application.ProcessingFailuresRepository;
import com.example.shipmentloading.fleet.application.VehicleEventPublisher;
import com.example.shipmentloading.fleet.application.VehicleRepository;
import com.example.shipmentloading.fleet.application.VehicleService;
import com.example.shipmentloading.fleet.infrastructure.*;
import com.example.shipmentloading.fleet.infrastructure.persistence.*;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class FleetConfiguration {

    @Bean
    public VehicleRepository vehicleRepository(SpringDataVehicleRepository springDataRepository,
                                               VehiclePersistenceMapper mapper) {
        return new JpaVehicleRepository(springDataRepository, mapper);
    }

    @Bean
    public VehicleEventPublisher vehicleEventPublisher(KafkaTemplate<String,String> kafkaTemplate,
                                                       JsonMapper jsonMapper, VehicleEventMapper vehicleEventMapper) {
        return new KafkaVehicleEventPublisher(kafkaTemplate, jsonMapper, vehicleEventMapper);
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

    @Bean
    public ProcessingFailuresRepository processingFailureRepository(SpringDataProcessingFailureRepository springDataRepository,
                                                                    ProcessingFailurePersistenceMapper mapper) {
        return new JpaProcessingFailureRepository(springDataRepository, mapper);
    }
}
