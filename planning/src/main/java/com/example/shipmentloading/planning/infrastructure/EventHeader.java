package com.example.shipmentloading.planning.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EventHeader(String eventType,String eventId) {}
