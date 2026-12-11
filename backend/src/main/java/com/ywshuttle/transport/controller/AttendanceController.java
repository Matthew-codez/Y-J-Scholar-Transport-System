package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.domain.Attendance;
import com.ywshuttle.transport.dto.AttendanceRequest;
import com.ywshuttle.transport.dto.AttendanceResponse;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.mapper.AttendanceMapper;
import com.ywshuttle.transport.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendances")
public class AttendanceController {
    private final AttendanceService service;
    private final AttendanceMapper mapper;

    public AttendanceController(AttendanceService service, AttendanceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAll() {
        List<AttendanceResponse> body = service.getAllAttendances().stream().map(AttendanceResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Attendances retrieved successfully", body));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> getById(@PathVariable Integer id) {
        Attendance entity = service.getAttendanceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", AttendanceResponse.from(entity)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> create(@Valid @RequestBody AttendanceRequest request) {
        Attendance saved = service.createAttendance(mapper.toEntity(request));
        return new ResponseEntity<>(ApiResponse.success("Attendance created successfully", AttendanceResponse.from(saved)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> update(@PathVariable Integer id, @Valid @RequestBody AttendanceRequest request) {
        Attendance updated = service.updateAttendance(id, mapper.toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Attendance updated successfully", AttendanceResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        service.deleteAttendance(id);
        return ResponseEntity.ok(ApiResponse.success("Attendance deleted successfully", null));
    }
}
