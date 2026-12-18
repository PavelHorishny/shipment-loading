--liquibase formatted sql

--changeset pavel:001-create-planning-schema
CREATE SCHEMA IF NOT EXISTS planning;

--changeset pavel: 001-create-planning-schema
CREATE TABLE planning.known_vehicles (
    vehicle_id  UUID    PRIMARY KEY,
    registration_number VARCHAR(20) NOT NULL,
    home_branch_id VARCHAR(25) NOT NULL,
    max_payload_kg INTEGER NOT NULL ,
    volume_cm3 BIGINT NOT NULL
);
--changeset pavel: 002-create-known-vehicles
CREATE TABLE planning.known_vehicle_equipment (
    vehicle_id UUID NOT NULL REFERENCES planning.known_vehicles (vehicle_id) ON DELETE CASCADE,
    equipment VARCHAR(50) NOT NULL,
    PRIMARY KEY (vehicle_id, equipment)
);

--changeset pavel: 004-create-processed-messages
CREATE TABLE planning.processed_messages(
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);