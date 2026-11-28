package com.example.shipmentloading.fleet.web;

import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.application.RegisterVehicleCommand;
import com.example.shipmentloading.fleet.domain.CargoSpace;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VehicleWebMapper {


    @Mapping(target = "cargoSpace", source = "request")
    RegisterVehicleCommand toCommand(RegisterVehicleRequest request);

    CargoSpace toCargoSpace(RegisterVehicleRequest request);

    default RegistrationNumber toRegistrationNumber(String value) {
        return new RegistrationNumber(value);
    }


    @Mapping(target = "registrationNumber", source = "registrationNumber.value")
    @Mapping(target = "lengthCm", source = "cargoSpace.lengthCm")
    @Mapping(target = "widthCm", source = "cargoSpace.widthCm")
    @Mapping(target = "heightCm", source = "cargoSpace.heightCm")
    @Mapping(target = "maxPayloadKg", source = "cargoSpace.maxPayloadKg")
    @Mapping(target = "volumeCm3", expression = "java(vehicle.getCargoSpace().volumeCm3())")
    VehicleResponse toResponse(Vehicle vehicle);

    List<VehicleResponse> toResponses(List<Vehicle> vehicles);

    default PageResponse<VehicleResponse> toPageResponse(PageResult<Vehicle> result) {
        return new PageResponse<>(
                toResponses(result.items()),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages());
    }
}
