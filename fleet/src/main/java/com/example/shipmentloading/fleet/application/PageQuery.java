package com.example.shipmentloading.fleet.application;

public record PageQuery(int page, int size) {
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative, but was: " + page);
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_SIZE + ", but was: " + size);
        }
    }

    public long offset() {
        return (long) page * size;
    }
}
