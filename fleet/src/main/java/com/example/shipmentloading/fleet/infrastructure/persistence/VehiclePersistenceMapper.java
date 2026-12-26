package com.example.shipmentloading.fleet.infrastructure.persistence;

import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VehiclePersistenceMapper {
    @Mapping(target = "registrationNumber", source = "registrationNumber.value")
    @Mapping(target = "lengthCm", source = "cargoSpace.lengthCm")
    @Mapping(target = "widthCm", source = "cargoSpace.widthCm")
    @Mapping(target = "heightCm", source = "cargoSpace.heightCm")
    @Mapping(target = "maxPayloadKg", source = "cargoSpace.maxPayloadKg")
    VehicleEntity toEntity(Vehicle vehicle);

    default Vehicle toDomain(VehicleEntity entity) {
        return Vehicle.restore(
                entity.getId(),
                new RegistrationNumber(entity.getRegistrationNumber()),
                new CargoSpace(entity.getLengthCm(), entity.getWidthCm(), entity.getHeightCm(), entity.getMaxPayloadKg()),
                entity.getEquipment(),
                entity.getHomeBranchId(),
                entity.getStatus());
    }
}
