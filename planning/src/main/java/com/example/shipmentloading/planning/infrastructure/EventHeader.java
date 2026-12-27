package com.example.shipmentloading.planning.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EventHeader(String eventType, UUID eventId) {}
