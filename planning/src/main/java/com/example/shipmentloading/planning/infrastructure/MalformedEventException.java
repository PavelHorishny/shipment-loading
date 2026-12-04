package com.example.shipmentloading.planning.infrastructure;

public class MalformedEventException extends RuntimeException{

    public MalformedEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
