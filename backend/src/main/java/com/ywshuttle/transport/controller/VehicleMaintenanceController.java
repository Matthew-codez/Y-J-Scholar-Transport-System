package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.VehicleMaintenance;
import com.ywshuttle.transport.dto.VehicleMaintenanceRequest;
import com.ywshuttle.transport.dto.VehicleMaintenanceResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.VehicleMaintenanceMapper;
import com.ywshuttle.transport.service.VehicleMaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-maintenances")
public class VehicleMaintenanceController {
    private final VehicleMaintenanceService service;
    private final VehicleMaintenanceMapper mapper;

    public VehicleMaintenanceController(VehicleMaintenanceService service, VehicleMaintenanceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleMaintenanceResponse>>> getAll() {
        List<VehicleMaintenanceResponse> body = service.getAllVehicleMaintenances().stream().map(VehicleMaintenanceResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("VehicleMaintenances retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleMaintenanceResponse>> getById(@PathVariable Integer id) {
        VehicleMaintenance entity = service.getVehicleMaintenanceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleMaintenance not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("VehicleMaintenance retrieved successfully", VehicleMaintenanceResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleMaintenanceResponse>> create(@Valid @RequestBody VehicleMaintenanceRequest request) {
        VehicleMaintenance saved = service.createVehicleMaintenance(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("VehicleMaintenance created successfully", VehicleMaintenanceResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleMaintenanceResponse>> update(@PathVariable Integer id, @Valid @RequestBody VehicleMaintenanceRequest request) {
        VehicleMaintenance updated = service.updateVehicleMaintenance(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("VehicleMaintenance updated successfully", VehicleMaintenanceResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteVehicleMaintenance(id);
        return ResponseEntity.ok(ApiResponse.success("VehicleMaintenance deleted successfully", null));
    }
}
