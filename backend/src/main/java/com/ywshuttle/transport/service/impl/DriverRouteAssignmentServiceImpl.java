package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.DriverRouteAssignment;
import com.ywshuttle.transport.repository.DriverRouteAssignmentRepository;
import com.ywshuttle.transport.service.DriverRouteAssignmentService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DriverRouteAssignmentServiceImpl implements DriverRouteAssignmentService {
    private final DriverRouteAssignmentRepository repository;
    private final AccessPolicy policy;

    public DriverRouteAssignmentServiceImpl(DriverRouteAssignmentRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(DriverRouteAssignment e) {
        return !policy.restricted() || (policy.ownsDriver(e.getDriver()));
    }

    @Override
    public DriverRouteAssignment createDriverRouteAssignment(DriverRouteAssignment entity) {
        return repository.save(entity);
    }

    @Override
    public List<DriverRouteAssignment> getAllDriverRouteAssignments() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<DriverRouteAssignment> getDriverRouteAssignmentById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public DriverRouteAssignment updateDriverRouteAssignment(Integer id, DriverRouteAssignment entityDetails) {
        DriverRouteAssignment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DriverRouteAssignment not found with id: " + id));
        entity.setDriver(entityDetails.getDriver());
        entity.setRoute(entityDetails.getRoute());
        entity.setStartDate(entityDetails.getStartDate());
        entity.setEndDate(entityDetails.getEndDate());
        return repository.save(entity);
    }

    @Override
    public void deleteDriverRouteAssignment(Integer id) {
        DriverRouteAssignment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DriverRouteAssignment not found with id: " + id));
        repository.delete(entity);
    }
}
