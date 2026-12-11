package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.VehiclePermit;
import com.ywshuttle.transport.dto.VehiclePermitRequest;
import com.ywshuttle.transport.dto.VehiclePermitResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.VehiclePermitMapper;
import com.ywshuttle.transport.service.VehiclePermitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-permits")
public class VehiclePermitController {
    private final VehiclePermitService service;
    private final VehiclePermitMapper mapper;

    public VehiclePermitController(VehiclePermitService service, VehiclePermitMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehiclePermitResponse>>> getAll() {
        List<VehiclePermitResponse> body = service.getAllVehiclePermits().stream().map(VehiclePermitResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("VehiclePermits retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehiclePermitResponse>> getById(@PathVariable Integer id) {
        VehiclePermit entity = service.getVehiclePermitById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehiclePermit not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("VehiclePermit retrieved successfully", VehiclePermitResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehiclePermitResponse>> create(@Valid @RequestBody VehiclePermitRequest request) {
        VehiclePermit saved = service.createVehiclePermit(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("VehiclePermit created successfully", VehiclePermitResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehiclePermitResponse>> update(@PathVariable Integer id, @Valid @RequestBody VehiclePermitRequest request) {
        VehiclePermit updated = service.updateVehiclePermit(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("VehiclePermit updated successfully", VehiclePermitResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteVehiclePermit(id);
        return ResponseEntity.ok(ApiResponse.success("VehiclePermit deleted successfully", null));
    }
}
