package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

public class UpdateRoleRequest {
    @NotNull
    private Role role;

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
