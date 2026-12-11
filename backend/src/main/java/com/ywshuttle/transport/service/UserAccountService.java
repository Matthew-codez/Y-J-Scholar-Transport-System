package com.ywshuttle.transport.service;

import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.domain.enums.Role;

import java.util.List;

public interface UserAccountService {
    List<UserAccount> getAllUsers();
    UserAccount updateRole(Long userId, Role newRole);
    UserAccount linkDriver(Long userId, Integer driverId);
}
