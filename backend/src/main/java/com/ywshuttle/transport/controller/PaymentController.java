package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Payment;
import com.ywshuttle.transport.dto.PaymentRequest;
import com.ywshuttle.transport.dto.PaymentResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.PaymentMapper;
import com.ywshuttle.transport.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    private final PaymentMapper mapper;

    public PaymentController(PaymentService service, PaymentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAll() {
        List<PaymentResponse> body = service.getAllPayments().stream().map(PaymentResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getById(@PathVariable Integer id) {
        Payment entity = service.getPaymentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", PaymentResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> create(@Valid @RequestBody PaymentRequest request) {
        Payment saved = service.createPayment(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Payment created successfully", PaymentResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> update(@PathVariable Integer id, @Valid @RequestBody PaymentRequest request) {
        Payment updated = service.updatePayment(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Payment updated successfully", PaymentResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deletePayment(id);
        return ResponseEntity.ok(ApiResponse.success("Payment deleted successfully", null));
    }
}
