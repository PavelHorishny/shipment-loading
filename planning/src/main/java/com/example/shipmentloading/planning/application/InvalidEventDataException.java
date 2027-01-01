package com.example.shipmentloading.planning.application;

import java.util.List;

public class InvalidEventDataException extends RuntimeException {

    public InvalidEventDataException(String eventType, List<String> problems) {
        super("Invalid " + eventType + ": " + String.join(", ", problems));
    }

}
