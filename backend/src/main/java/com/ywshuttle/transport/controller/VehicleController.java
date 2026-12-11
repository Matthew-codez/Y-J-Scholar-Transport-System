package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.dto.VehicleRequest;
import com.ywshuttle.transport.dto.VehicleResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.VehicleMapper;
import com.ywshuttle.transport.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService service;
    private final VehicleMapper mapper;

    public VehicleController(VehicleService service, VehicleMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAll() {
        List<VehicleResponse> body = service.getAllVehicles().stream().map(VehicleResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> getById(@PathVariable Integer id) {
        Vehicle entity = service.getVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", VehicleResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> create(@Valid @RequestBody VehicleRequest request) {
        Vehicle saved = service.createVehicle(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Vehicle created successfully", VehicleResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> update(@PathVariable Integer id, @Valid @RequestBody VehicleRequest request) {
        Vehicle updated = service.updateVehicle(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Vehicle updated successfully", VehicleResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle deleted successfully", null));
    }
}
