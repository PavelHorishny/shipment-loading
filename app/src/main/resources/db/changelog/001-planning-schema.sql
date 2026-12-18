CREATE SCHEMA IF NOT EXISTS planning;

CREATE TABLE planning.known_vehicles (
    vehicle_id  UUID    PRIMARY KEY,
    registration_number VARCHAR(20) NOT NULL,
    home_branch_id VARCHAR(25) NOT NULL,
    max_payload_kg INTEGER,
    volume_cm_3 INTEGER,
);

CREATE TABLE planning.processed_messages(
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);