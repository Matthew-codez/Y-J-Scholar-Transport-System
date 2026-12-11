package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.repository.FuelExpenseRepository;
import com.ywshuttle.transport.service.FuelExpenseService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FuelExpenseServiceImpl implements FuelExpenseService {
    private final FuelExpenseRepository repository;
    private final AccessPolicy policy;

    public FuelExpenseServiceImpl(FuelExpenseRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(FuelExpense e) {
        return !policy.restricted() || (policy.ownsVehicle(e.getVehicle()));
    }

    @Override
    public FuelExpense createFuelExpense(FuelExpense entity) {
        if (!permitted(entity)) {
            throw new AccessDeniedException("You are not allowed to create records for another driver");
        }
        return repository.save(entity);
    }

    @Override
    public List<FuelExpense> getAllFuelExpenses() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<FuelExpense> getFuelExpenseById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public FuelExpense updateFuelExpense(Integer id, FuelExpense entityDetails) {
        FuelExpense entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FuelExpense not found with id: " + id));
        if (!permitted(entity)) {
            throw new ResourceNotFoundException("FuelExpense not found with id: " + id);
        }
        if (!permitted(entityDetails)) {
            throw new AccessDeniedException("You are not allowed to assign this record to another driver");
        }
        entity.setDate(entityDetails.getDate());
        entity.setCost(entityDetails.getCost());
        entity.setLitres(entityDetails.getLitres());
        entity.setVehicle(entityDetails.getVehicle());
        return repository.save(entity);
    }

    @Override
    public void deleteFuelExpense(Integer id) {
        FuelExpense entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FuelExpense not found with id: " + id));
        repository.delete(entity);
    }
}
