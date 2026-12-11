package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.repository.ScholarRepository;
import com.ywshuttle.transport.service.ScholarService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ScholarServiceImpl implements ScholarService {
    private final ScholarRepository repository;
    private final AccessPolicy policy;

    public ScholarServiceImpl(ScholarRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(Scholar e) {
        return !policy.restricted() || (policy.onMyRoute(e.getRoute()));
    }

    @Override
    public Scholar createScholar(Scholar entity) {
        return repository.save(entity);
    }

    @Override
    public List<Scholar> getAllScholars() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<Scholar> getScholarById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public Scholar updateScholar(Integer id, Scholar entityDetails) {
        Scholar entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholar not found with id: " + id));
        entity.setName(entityDetails.getName());
        entity.setPickupAddress(entityDetails.getPickupAddress());
        entity.setDropoffAddress(entityDetails.getDropoffAddress());
        entity.setScholarStatus(entityDetails.getScholarStatus());
        entity.setParent(entityDetails.getParent());
        entity.setSchool(entityDetails.getSchool());
        entity.setRoute(entityDetails.getRoute());
        return repository.save(entity);
    }

    @Override
    public void deleteScholar(Integer id) {
        Scholar entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholar not found with id: " + id));
        repository.delete(entity);
    }
}
