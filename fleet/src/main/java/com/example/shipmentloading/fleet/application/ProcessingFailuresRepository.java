package com.example.shipmentloading.fleet.application;

import com.example.shipmentloading.fleet.domain.ProcessingFailure;

import java.util.List;
import java.util.UUID;

public interface ProcessingFailuresRepository {

    void save(ProcessingFailure failure);
    //Pagination ??
    List<ProcessingFailure> findByCausationEventId(UUID causationEventId);

}
