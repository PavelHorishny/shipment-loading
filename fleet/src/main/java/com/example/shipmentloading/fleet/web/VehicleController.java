package com.example.shipmentloading.fleet.web;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.domain.Vehicle;
import com.example.shipmentloading.fleet.application.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final VehicleWebMapper vehicleWebMapper;

    @PostMapping
    public ResponseEntity<VehicleResponse> register(@RequestBody RegisterVehicleRequest request) {
        Vehicle vehicle = vehicleService.register(vehicleWebMapper.toCommand(request));

        URI location = URI.create("/api/v1/vehicles/" + vehicle.getId());
        return ResponseEntity.created(location).body(vehicleWebMapper.toResponse(vehicle));
    }

    @GetMapping("/{id}")
    public VehicleResponse getById(@PathVariable UUID id) {
        return vehicleWebMapper.toResponse(vehicleService.getById(id));
    }

    @GetMapping
    public PageResponse<VehicleResponse> getAll(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        PageResult<Vehicle> result = vehicleService.getAll(new PageQuery(page, size));
        return vehicleWebMapper.toPageResponse(result);
    }
}
