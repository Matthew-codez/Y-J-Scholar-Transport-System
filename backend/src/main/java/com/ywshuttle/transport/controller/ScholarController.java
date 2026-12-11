package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.dto.ScholarRequest;
import com.ywshuttle.transport.dto.ScholarResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.ScholarMapper;
import com.ywshuttle.transport.service.ScholarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scholars")
public class ScholarController {
    private final ScholarService service;
    private final ScholarMapper mapper;

    public ScholarController(ScholarService service, ScholarMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScholarResponse>>> getAll() {
        List<ScholarResponse> body = service.getAllScholars().stream().map(ScholarResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Scholars retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScholarResponse>> getById(@PathVariable Integer id) {
        Scholar entity = service.getScholarById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholar not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Scholar retrieved successfully", ScholarResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScholarResponse>> create(@Valid @RequestBody ScholarRequest request) {
        Scholar saved = service.createScholar(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Scholar created successfully", ScholarResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScholarResponse>> update(@PathVariable Integer id, @Valid @RequestBody ScholarRequest request) {
        Scholar updated = service.updateScholar(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Scholar updated successfully", ScholarResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteScholar(id);
        return ResponseEntity.ok(ApiResponse.success("Scholar deleted successfully", null));
    }
}
