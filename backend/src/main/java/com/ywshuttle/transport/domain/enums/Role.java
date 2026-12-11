package com.ywshuttle.transport.domain.enums;
/**
 * Application roles. Stored as plain text in user_accounts.role and mapped by
 * Spring Security to ROLE_<name>.
 *
 * ADMIN  - owner / office: full access and user management
 * DRIVER - records trips, fuel and attendance; read-only on reference data
 * PARENT - reserved for the parent portal (no access until ownership checks exist)
 * USER   - default for self-registration: can log in but has no access to data
 */
public enum Role {
    ADMIN,
    DRIVER,
    PARENT,
    USER
}
