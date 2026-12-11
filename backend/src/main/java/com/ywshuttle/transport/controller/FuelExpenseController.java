package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.dto.FuelExpenseRequest;
import com.ywshuttle.transport.dto.FuelExpenseResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.FuelExpenseMapper;
import com.ywshuttle.transport.service.FuelExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fuel-expenses")
public class FuelExpenseController {
    private final FuelExpenseService service;
    private final FuelExpenseMapper mapper;

    public FuelExpenseController(FuelExpenseService service, FuelExpenseMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FuelExpenseResponse>>> getAll() {
        List<FuelExpenseResponse> body = service.getAllFuelExpenses().stream().map(FuelExpenseResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("FuelExpenses retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FuelExpenseResponse>> getById(@PathVariable Integer id) {
        FuelExpense entity = service.getFuelExpenseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FuelExpense not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("FuelExpense retrieved successfully", FuelExpenseResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FuelExpenseResponse>> create(@Valid @RequestBody FuelExpenseRequest request) {
        FuelExpense saved = service.createFuelExpense(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("FuelExpense created successfully", FuelExpenseResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FuelExpenseResponse>> update(@PathVariable Integer id, @Valid @RequestBody FuelExpenseRequest request) {
        FuelExpense updated = service.updateFuelExpense(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("FuelExpense updated successfully", FuelExpenseResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteFuelExpense(id);
        return ResponseEntity.ok(ApiResponse.success("FuelExpense deleted successfully", null));
    }
}
