package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.School;
import com.ywshuttle.transport.dto.SchoolRequest;
import com.ywshuttle.transport.dto.SchoolResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.SchoolMapper;
import com.ywshuttle.transport.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
public class SchoolController {
    private final SchoolService service;
    private final SchoolMapper mapper;

    public SchoolController(SchoolService service, SchoolMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SchoolResponse>>> getAll() {
        List<SchoolResponse> body = service.getAllSchools().stream().map(SchoolResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Schools retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SchoolResponse>> getById(@PathVariable Integer id) {
        School entity = service.getSchoolById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("School retrieved successfully", SchoolResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SchoolResponse>> create(@Valid @RequestBody SchoolRequest request) {
        School saved = service.createSchool(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("School created successfully", SchoolResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SchoolResponse>> update(@PathVariable Integer id, @Valid @RequestBody SchoolRequest request) {
        School updated = service.updateSchool(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("School updated successfully", SchoolResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteSchool(id);
        return ResponseEntity.ok(ApiResponse.success("School deleted successfully", null));
    }
}
