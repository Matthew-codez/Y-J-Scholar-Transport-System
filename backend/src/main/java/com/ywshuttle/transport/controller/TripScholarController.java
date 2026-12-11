package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.TripScholar;
import com.ywshuttle.transport.dto.TripScholarRequest;
import com.ywshuttle.transport.dto.TripScholarResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.TripScholarMapper;
import com.ywshuttle.transport.service.TripScholarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trip-scholars")
public class TripScholarController {
    private final TripScholarService service;
    private final TripScholarMapper mapper;

    public TripScholarController(TripScholarService service, TripScholarMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TripScholarResponse>>> getAll() {
        List<TripScholarResponse> body = service.getAllTripScholars().stream().map(TripScholarResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("TripScholars retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TripScholarResponse>> getById(@PathVariable Integer id) {
        TripScholar entity = service.getTripScholarById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TripScholar not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("TripScholar retrieved successfully", TripScholarResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TripScholarResponse>> create(@Valid @RequestBody TripScholarRequest request) {
        TripScholar saved = service.createTripScholar(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("TripScholar created successfully", TripScholarResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TripScholarResponse>> update(@PathVariable Integer id, @Valid @RequestBody TripScholarRequest request) {
        TripScholar updated = service.updateTripScholar(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("TripScholar updated successfully", TripScholarResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteTripScholar(id);
        return ResponseEntity.ok(ApiResponse.success("TripScholar deleted successfully", null));
    }
}
