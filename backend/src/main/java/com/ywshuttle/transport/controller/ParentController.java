package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Parent;
import com.ywshuttle.transport.dto.ParentRequest;
import com.ywshuttle.transport.dto.ParentResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.ParentMapper;
import com.ywshuttle.transport.service.ParentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parents")
public class ParentController {
    private final ParentService service;
    private final ParentMapper mapper;

    public ParentController(ParentService service, ParentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ParentResponse>>> getAll() {
        List<ParentResponse> body = service.getAllParents().stream().map(ParentResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Parents retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ParentResponse>> getById(@PathVariable Integer id) {
        Parent entity = service.getParentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Parent retrieved successfully", ParentResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ParentResponse>> create(@Valid @RequestBody ParentRequest request) {
        Parent saved = service.createParent(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Parent created successfully", ParentResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ParentResponse>> update(@PathVariable Integer id, @Valid @RequestBody ParentRequest request) {
        Parent updated = service.updateParent(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Parent updated successfully", ParentResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteParent(id);
        return ResponseEntity.ok(ApiResponse.success("Parent deleted successfully", null));
    }
}
