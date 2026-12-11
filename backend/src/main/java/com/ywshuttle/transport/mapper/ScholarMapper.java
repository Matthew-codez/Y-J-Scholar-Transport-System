package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.dto.ScholarRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.ParentRepository;
import com.ywshuttle.transport.repository.RouteRepository;
import com.ywshuttle.transport.repository.SchoolRepository;
import org.springframework.stereotype.Component;

@Component
public class ScholarMapper {

    private final ParentRepository parentRepository;
    private final RouteRepository routeRepository;
    private final SchoolRepository schoolRepository;

    public ScholarMapper(ParentRepository parentRepository, RouteRepository routeRepository, SchoolRepository schoolRepository) {
        this.parentRepository = parentRepository;
        this.routeRepository = routeRepository;
        this.schoolRepository = schoolRepository;
    }

    public Scholar toEntity(ScholarRequest r) {
        Scholar e = new Scholar();
        e.setName(r.name());
        e.setPickupAddress(r.pickupAddress());
        e.setDropoffAddress(r.dropoffAddress());
        e.setScholarStatus(r.scholarStatus());
        e.setParent(r.parentId() == null ? null : parentRepository.findById(r.parentId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + r.parentId())));
        e.setSchool(r.schoolId() == null ? null : schoolRepository.findById(r.schoolId())
                .orElseThrow(() -> new ResourceNotFoundException("School not found with id: " + r.schoolId())));
        e.setRoute(r.routeId() == null ? null : routeRepository.findById(r.routeId())
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + r.routeId())));
        return e;
    }
}
