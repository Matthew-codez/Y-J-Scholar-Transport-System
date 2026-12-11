package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.UserAccount;

/** Safe view of a user account: never exposes the password hash. */
public class UserResponse {
    private final Long userId;
    private final String username;
    private final String email;
    private final String role;
    private final Integer driverId;

    public UserResponse(Long userId, String username, String email, String role, Integer driverId) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.driverId = driverId;
    }

    public static UserResponse from(UserAccount user) {
        Integer driverId = user.getDriver() == null ? null : user.getDriver().getDriverId();
        return new UserResponse(user.getUserId(), user.getUsername(), user.getEmail(), user.getRole(), driverId);
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Integer getDriverId() { return driverId; }
}
