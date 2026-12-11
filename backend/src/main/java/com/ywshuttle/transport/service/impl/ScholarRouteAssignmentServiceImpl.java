package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.ScholarRouteAssignment;
import com.ywshuttle.transport.repository.ScholarRouteAssignmentRepository;
import com.ywshuttle.transport.service.ScholarRouteAssignmentService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ScholarRouteAssignmentServiceImpl implements ScholarRouteAssignmentService {
    private final ScholarRouteAssignmentRepository repository;
    private final AccessPolicy policy;

    public ScholarRouteAssignmentServiceImpl(ScholarRouteAssignmentRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(ScholarRouteAssignment e) {
        return !policy.restricted() || (policy.onMyRoute(e.getRoute()));
    }

    @Override
    public ScholarRouteAssignment createScholarRouteAssignment(ScholarRouteAssignment entity) {
        return repository.save(entity);
    }

    @Override
    public List<ScholarRouteAssignment> getAllScholarRouteAssignments() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<ScholarRouteAssignment> getScholarRouteAssignmentById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public ScholarRouteAssignment updateScholarRouteAssignment(Integer id, ScholarRouteAssignment entityDetails) {
        ScholarRouteAssignment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ScholarRouteAssignment not found with id: " + id));
        entity.setScholar(entityDetails.getScholar());
        entity.setRoute(entityDetails.getRoute());
        entity.setStartDate(entityDetails.getStartDate());
        entity.setEndDate(entityDetails.getEndDate());
        return repository.save(entity);
    }

    @Override
    public void deleteScholarRouteAssignment(Integer id) {
        ScholarRouteAssignment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ScholarRouteAssignment not found with id: " + id));
        repository.delete(entity);
    }
}
