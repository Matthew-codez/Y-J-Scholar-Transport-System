package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.dto.RouteRequest;
import com.ywshuttle.transport.dto.RouteResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.RouteMapper;
import com.ywshuttle.transport.service.RouteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteController {
    private final RouteService service;
    private final RouteMapper mapper;

    public RouteController(RouteService service, RouteMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RouteResponse>>> getAll() {
        List<RouteResponse> body = service.getAllRoutes().stream().map(RouteResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Routes retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteResponse>> getById(@PathVariable Integer id) {
        Route entity = service.getRouteById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Route retrieved successfully", RouteResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RouteResponse>> create(@Valid @RequestBody RouteRequest request) {
        Route saved = service.createRoute(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Route created successfully", RouteResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteResponse>> update(@PathVariable Integer id, @Valid @RequestBody RouteRequest request) {
        Route updated = service.updateRoute(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Route updated successfully", RouteResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.success("Route deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<RouteResponse>>> searchRoutes(@RequestParam String pickupArea) {
        List<RouteResponse> routes = service.searchRoutesByPickupArea(pickupArea).stream().map(RouteResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Routes found successfully", routes));
    }
}
