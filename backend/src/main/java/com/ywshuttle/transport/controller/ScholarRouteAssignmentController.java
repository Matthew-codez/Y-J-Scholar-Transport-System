package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.ScholarRouteAssignment;
import com.ywshuttle.transport.dto.ScholarRouteAssignmentRequest;
import com.ywshuttle.transport.dto.ScholarRouteAssignmentResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.ScholarRouteAssignmentMapper;
import com.ywshuttle.transport.service.ScholarRouteAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scholar-route-assignments")
public class ScholarRouteAssignmentController {
    private final ScholarRouteAssignmentService service;
    private final ScholarRouteAssignmentMapper mapper;

    public ScholarRouteAssignmentController(ScholarRouteAssignmentService service, ScholarRouteAssignmentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScholarRouteAssignmentResponse>>> getAll() {
        List<ScholarRouteAssignmentResponse> body = service.getAllScholarRouteAssignments().stream().map(ScholarRouteAssignmentResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("ScholarRouteAssignments retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScholarRouteAssignmentResponse>> getById(@PathVariable Integer id) {
        ScholarRouteAssignment entity = service.getScholarRouteAssignmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ScholarRouteAssignment not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("ScholarRouteAssignment retrieved successfully", ScholarRouteAssignmentResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScholarRouteAssignmentResponse>> create(@Valid @RequestBody ScholarRouteAssignmentRequest request) {
        ScholarRouteAssignment saved = service.createScholarRouteAssignment(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("ScholarRouteAssignment created successfully", ScholarRouteAssignmentResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScholarRouteAssignmentResponse>> update(@PathVariable Integer id, @Valid @RequestBody ScholarRouteAssignmentRequest request) {
        ScholarRouteAssignment updated = service.updateScholarRouteAssignment(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("ScholarRouteAssignment updated successfully", ScholarRouteAssignmentResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteScholarRouteAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("ScholarRouteAssignment deleted successfully", null));
    }
}
