--liquibase formatted sql

--changeset pavel:fleet-001-create-schema
CREATE SCHEMA IF NOT EXISTS fleet;

--changeset pavel:fleet-002-create-vehicles
CREATE TABLE fleet.vehicles (
    id                  UUID        PRIMARY KEY,
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    length_cm           INTEGER     NOT NULL,
    width_cm            INTEGER     NOT NULL,
    height_cm           INTEGER     NOT NULL,
    max_payload_kg      INTEGER     NOT NULL,
    home_branch_id      VARCHAR(25) NOT NULL,
    status              VARCHAR(20) NOT NULL
);

--changeset pavel:fleet-003-create-vehicle-equipment
CREATE TABLE fleet.vehicle_equipment (
    vehicle_id UUID        NOT NULL REFERENCES fleet.vehicles (id) ON DELETE CASCADE,
    equipment  VARCHAR(20) NOT NULL,
    PRIMARY KEY (vehicle_id, equipment)
);