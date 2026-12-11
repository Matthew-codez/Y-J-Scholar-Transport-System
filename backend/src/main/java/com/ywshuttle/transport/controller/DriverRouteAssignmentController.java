package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.DriverRouteAssignment;
import com.ywshuttle.transport.dto.DriverRouteAssignmentRequest;
import com.ywshuttle.transport.dto.DriverRouteAssignmentResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.DriverRouteAssignmentMapper;
import com.ywshuttle.transport.service.DriverRouteAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver-route-assignments")
public class DriverRouteAssignmentController {
    private final DriverRouteAssignmentService service;
    private final DriverRouteAssignmentMapper mapper;

    public DriverRouteAssignmentController(DriverRouteAssignmentService service, DriverRouteAssignmentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverRouteAssignmentResponse>>> getAll() {
        List<DriverRouteAssignmentResponse> body = service.getAllDriverRouteAssignments().stream().map(DriverRouteAssignmentResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("DriverRouteAssignments retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverRouteAssignmentResponse>> getById(@PathVariable Integer id) {
        DriverRouteAssignment entity = service.getDriverRouteAssignmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DriverRouteAssignment not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("DriverRouteAssignment retrieved successfully", DriverRouteAssignmentResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DriverRouteAssignmentResponse>> create(@Valid @RequestBody DriverRouteAssignmentRequest request) {
        DriverRouteAssignment saved = service.createDriverRouteAssignment(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("DriverRouteAssignment created successfully", DriverRouteAssignmentResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverRouteAssignmentResponse>> update(@PathVariable Integer id, @Valid @RequestBody DriverRouteAssignmentRequest request) {
        DriverRouteAssignment updated = service.updateDriverRouteAssignment(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("DriverRouteAssignment updated successfully", DriverRouteAssignmentResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteDriverRouteAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("DriverRouteAssignment deleted successfully", null));
    }
}
