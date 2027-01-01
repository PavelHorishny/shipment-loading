package com.example.shipmentloading.planning.application;

import com.example.shipmentloading.planning.infrastructure.NonRetryableEventException;

import java.util.List;

public class InvalidEventDataException extends NonRetryableEventException {

    public InvalidEventDataException(String eventType, List<String> problems) {
        super("Invalid " + eventType + ": " + String.join(", ", problems));
    }

}
