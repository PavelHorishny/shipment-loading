package com.example.shipmentloading.planning.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_messages", schema = "planning")
@NoArgsConstructor
public class ProcessedMessageEntity implements Persistable<UUID> {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public ProcessedMessageEntity(UUID eventId){
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }

    @Override
    public @Nullable UUID getId() {
        return null;
    }

    @Override
    public boolean isNew() {
        return false;
    }
}
