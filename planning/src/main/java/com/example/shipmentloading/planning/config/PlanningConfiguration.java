package com.example.shipmentloading.planning.config;

import com.example.shipmentloading.events.Topics;
import com.example.shipmentloading.planning.application.KnownVehicleRepository;
import com.example.shipmentloading.planning.application.ProcessedEventStore;
import com.example.shipmentloading.planning.application.VehicleRegisteredHandler;
import com.example.shipmentloading.planning.infrastructure.NonRetryableEventException;
import com.example.shipmentloading.planning.infrastructure.persistence.JpaKnownVehicleRepository;
import com.example.shipmentloading.planning.infrastructure.persistence.JpaProcessedEventStore;
import com.example.shipmentloading.planning.infrastructure.persistence.SpringDataKnownVehicleRepository;
import com.example.shipmentloading.planning.infrastructure.persistence.SpringDataProcessedMessageRepository;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class PlanningConfiguration {

    @Bean
    public KnownVehicleRepository knownVehicleRepository(SpringDataKnownVehicleRepository springDataRepository) {
        return new JpaKnownVehicleRepository(springDataRepository);
    }

    @Bean
    public ProcessedEventStore processedEventStore(SpringDataProcessedMessageRepository repository) {
        return new JpaProcessedEventStore(repository);
    }

    @Bean
    public VehicleRegisteredHandler vehicleRegisteredHandler (KnownVehicleRepository knownVehicleRepository,
                                                              ProcessedEventStore processedEventStore,
                                                              TransactionOperations transactionOperations) {
        return new VehicleRegisteredHandler(knownVehicleRepository, processedEventStore, transactionOperations);
    }

    @Bean
    public NewTopic vehicleEventsDltTopic() {
        return TopicBuilder.name(Topics.FLEET_VEHICLE_EVENTS_DLT)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String,String> kafkaTemplate) {

        DeadLetterPublishingRecoverer recoverer =
        new DeadLetterPublishingRecoverer(
            kafkaTemplate, (record, exception) -> new TopicPartition(Topics.FLEET_VEHICLE_EVENTS_DLT, record.partition()));

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));

        errorHandler.addNotRetryableExceptions(NonRetryableEventException.class);
        errorHandler.setCommitRecovered(true);

        return errorHandler;
    }
}
