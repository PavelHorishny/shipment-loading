package com.example.shipmentloading.fleet.application;

import java.util.List;

public record PageResult<T>(List<T> items, int page, int size, long totalElements) {

    public int totalPages() {
        return (int) Math.ceil((double) totalElements / size);
    }
}
