--liquibase formatted sql

--changeset pavel:fleet-004-create-processing-failures
CREATE TABLE fleet.processing_failures (
    id                   UUID         PRIMARY KEY,
    causation_event_id   UUID,
    causation_event_type VARCHAR(50),
    message_key          VARCHAR(100),
    failed_by            VARCHAR(50)  NOT NULL,
    reason_code          VARCHAR(100) NOT NULL,
    reason_message       TEXT,
    occurred_at          TIMESTAMPTZ  NOT NULL,
    received_at          TIMESTAMPTZ  NOT NULL
);

--changeset pavel:fleet-005-index-processing-failures-causation
CREATE INDEX idx_processing_failures_causation ON fleet.processing_failures (causation_event_id);