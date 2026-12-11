package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.repository.VehicleRepository;
import com.ywshuttle.transport.service.VehicleService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleServiceImpl implements VehicleService {
    private final VehicleRepository repository;
    private final AccessPolicy policy;

    public VehicleServiceImpl(VehicleRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(Vehicle e) {
        return !policy.restricted() || (policy.ownsVehicle(e));
    }

    @Override
    public Vehicle createVehicle(Vehicle entity) {
        return repository.save(entity);
    }

    @Override
    public List<Vehicle> getAllVehicles() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<Vehicle> getVehicleById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public Vehicle updateVehicle(Integer id, Vehicle entityDetails) {
        Vehicle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        entity.setRegNo(entityDetails.getRegNo());
        entity.setCapacity(entityDetails.getCapacity());
        entity.setType(entityDetails.getType());
        entity.setStatus(entityDetails.getStatus());
        entity.setDriver(entityDetails.getDriver());
        return repository.save(entity);
    }

    @Override
    public void deleteVehicle(Integer id) {
        Vehicle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        repository.delete(entity);
    }
}
