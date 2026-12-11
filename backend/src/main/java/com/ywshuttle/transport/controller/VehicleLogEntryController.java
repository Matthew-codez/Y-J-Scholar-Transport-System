package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.dto.VehicleLogEntryRequest;
import com.ywshuttle.transport.dto.VehicleLogEntryResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.VehicleLogEntryMapper;
import com.ywshuttle.transport.service.VehicleLogEntryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-log-entries")
public class VehicleLogEntryController {
    private final VehicleLogEntryService service;
    private final VehicleLogEntryMapper mapper;

    public VehicleLogEntryController(VehicleLogEntryService service, VehicleLogEntryMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleLogEntryResponse>>> getAll() {
        List<VehicleLogEntryResponse> body = service.getAllVehicleLogEntrys().stream().map(VehicleLogEntryResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("VehicleLogEntrys retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleLogEntryResponse>> getById(@PathVariable Integer id) {
        VehicleLogEntry entity = service.getVehicleLogEntryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLogEntry not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("VehicleLogEntry retrieved successfully", VehicleLogEntryResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleLogEntryResponse>> create(@Valid @RequestBody VehicleLogEntryRequest request) {
        VehicleLogEntry saved = service.createVehicleLogEntry(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("VehicleLogEntry created successfully", VehicleLogEntryResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleLogEntryResponse>> update(@PathVariable Integer id, @Valid @RequestBody VehicleLogEntryRequest request) {
        VehicleLogEntry updated = service.updateVehicleLogEntry(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("VehicleLogEntry updated successfully", VehicleLogEntryResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteVehicleLogEntry(id);
        return ResponseEntity.ok(ApiResponse.success("VehicleLogEntry deleted successfully", null));
    }
}
