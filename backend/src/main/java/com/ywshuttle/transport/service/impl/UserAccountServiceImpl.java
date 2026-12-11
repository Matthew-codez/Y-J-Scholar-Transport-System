package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.domain.enums.Role;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.DriverRepository;
import com.ywshuttle.transport.repository.UserAccountRepository;
import com.ywshuttle.transport.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserAccountServiceImpl implements UserAccountService {
    private final UserAccountRepository repository;
    private final DriverRepository driverRepository;

    public UserAccountServiceImpl(UserAccountRepository repository, DriverRepository driverRepository) {
        this.repository = repository;
        this.driverRepository = driverRepository;
    }

    @Override
    public List<UserAccount> getAllUsers() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public UserAccount updateRole(Long userId, Role newRole) {
        UserAccount user = repository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId));

        boolean demotingAdmin = Role.ADMIN.name().equals(user.getRole()) && newRole != Role.ADMIN;
        if (demotingAdmin && repository.countByRole(Role.ADMIN.name()) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot remove the last ADMIN");
        }

        user.setRole(newRole.name());
        return repository.save(user);
    }

    @Override
    @Transactional
    public UserAccount linkDriver(Long userId, Integer driverId) {
        UserAccount user = repository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + userId));
        Driver driver = null;
        if (driverId != null) {
            driver = driverRepository.findById(driverId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));
        }
        user.setDriver(driver);
        return repository.save(user);
    }
}
