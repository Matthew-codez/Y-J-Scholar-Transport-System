package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.dto.DriverRequest;
import com.ywshuttle.transport.dto.DriverResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.DriverMapper;
import com.ywshuttle.transport.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {
    private final DriverService service;
    private final DriverMapper mapper;

    public DriverController(DriverService service, DriverMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getAll() {
        List<DriverResponse> body = service.getAllDrivers().stream().map(DriverResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Drivers retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> getById(@PathVariable Integer id) {
        Driver entity = service.getDriverById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Driver retrieved successfully", DriverResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DriverResponse>> create(@Valid @RequestBody DriverRequest request) {
        Driver saved = service.createDriver(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Driver created successfully", DriverResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> update(@PathVariable Integer id, @Valid @RequestBody DriverRequest request) {
        Driver updated = service.updateDriver(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Driver updated successfully", DriverResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteDriver(id);
        return ResponseEntity.ok(ApiResponse.success("Driver deleted successfully", null));
    }
}
