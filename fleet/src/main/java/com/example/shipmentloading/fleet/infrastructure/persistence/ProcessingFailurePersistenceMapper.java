package com.example.shipmentloading.fleet.infrastructure.persistence;

import com.example.shipmentloading.fleet.domain.ProcessingFailure;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProcessingFailurePersistenceMapper {

    ProcessingFailureEntity toEntity(ProcessingFailure failure);

    ProcessingFailure toDomain(ProcessingFailureEntity entity);
}