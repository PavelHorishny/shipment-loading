package com.example.shipmentloading.planning.infrastructure.persistence;


import com.example.shipmentloading.planning.domain.KnownVehicle;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KnownVehiclePersistenceMapper {

    KnownVehicleEntity toEntity(KnownVehicle vehicle);

    KnownVehicle toDomain(KnownVehicleEntity entity);
}
