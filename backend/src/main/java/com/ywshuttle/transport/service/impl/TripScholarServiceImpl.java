package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.TripScholar;
import com.ywshuttle.transport.repository.TripScholarRepository;
import com.ywshuttle.transport.service.TripScholarService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TripScholarServiceImpl implements TripScholarService {
    private final TripScholarRepository repository;
    private final AccessPolicy policy;

    public TripScholarServiceImpl(TripScholarRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(TripScholar e) {
        return !policy.restricted() || (e.getVehicleLogEntry() != null && policy.ownsVehicle(e.getVehicleLogEntry().getVehicle()));
    }

    /** Drivers may only add scholars and routes that are assigned to them. */
    private void checkDriverRoute(TripScholar trip) {
        if (!policy.restricted()) {
            return;
        }

        boolean tripRouteAllowed = policy.onMyRoute(trip.getRoute());
        boolean scholarAllowed = trip.getScholar() != null
                && policy.onMyRoute(trip.getScholar().getRoute());

        if (!tripRouteAllowed || !scholarAllowed) {
            throw new AccessDeniedException("This scholar or route is not assigned to you");
        }
    }

    @Override
    public TripScholar createTripScholar(TripScholar entity) {
        if (!permitted(entity)) {
            throw new AccessDeniedException("You are not allowed to create records for another driver");
        }
        checkDriverRoute(entity);
        return repository.save(entity);
    }

    @Override
    public List<TripScholar> getAllTripScholars() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<TripScholar> getTripScholarById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public TripScholar updateTripScholar(Integer id, TripScholar entityDetails) {
        TripScholar entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TripScholar not found with id: " + id));
        if (!permitted(entity)) {
            throw new ResourceNotFoundException("TripScholar not found with id: " + id);
        }
        if (!permitted(entityDetails)) {
            throw new AccessDeniedException("You are not allowed to assign this record to another driver");
        }
        checkDriverRoute(entityDetails);
        entity.setScholar(entityDetails.getScholar());
        entity.setRoute(entityDetails.getRoute());
        entity.setVehicleLogEntry(entityDetails.getVehicleLogEntry());
        return repository.save(entity);
    }

    @Override
    public void deleteTripScholar(Integer id) {
        TripScholar entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TripScholar not found with id: " + id));
        repository.delete(entity);
    }
}