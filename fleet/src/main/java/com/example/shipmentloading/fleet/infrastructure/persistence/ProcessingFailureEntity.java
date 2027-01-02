package com.example.shipmentloading.fleet.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processing_failures", schema = "fleet")
@Getter
@Setter
@NoArgsConstructor
public class ProcessingFailureEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "causation_event_id")
    private UUID causationEventId;

    @Column(name = "causation_event_type", length = 50)
    private String causationEventType;

    @Column(name = "message_key", length = 100)
    private String messageKey;

    @Column(name = "failed_by", nullable = false, length = 50)
    private String failedBy;

    @Column(name = "reason_code", nullable = false, length = 100)
    private String reasonCode;

    @Column(name = "reason_message")
    private String reasonMessage;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;
}
