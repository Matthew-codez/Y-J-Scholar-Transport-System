package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.dto.LinkDriverRequest;
import com.ywshuttle.transport.dto.UpdateRoleRequest;
import com.ywshuttle.transport.dto.UserResponse;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** User management. Restricted to ADMIN by the rules in SecurityConfig (/api/** default). */
@RestController
@RequestMapping("/api/users")
public class UserAccountController {
    private final UserAccountService service;

    public UserAccountController(UserAccountService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAll() {
        List<UserResponse> users = service.getAllUsers().stream().map(UserResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        UserResponse updated = UserResponse.from(service.updateRole(id, request.getRole()));
        return ResponseEntity.ok(ApiResponse.success("Role updated successfully", updated));
    }

    /** Links a login account to a Driver record so the driver only sees their own data. */
    @PutMapping("/{id}/driver")
    public ResponseEntity<ApiResponse<UserResponse>> linkDriver(@PathVariable Long id, @RequestBody LinkDriverRequest request) {
        UserResponse updated = UserResponse.from(service.linkDriver(id, request.driverId()));
        return ResponseEntity.ok(ApiResponse.success("Driver link updated successfully", updated));
    }
}
