package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.ScholarRouteAssignment;
import com.ywshuttle.transport.dto.ScholarRouteAssignmentRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.RouteRepository;
import com.ywshuttle.transport.repository.ScholarRepository;
import org.springframework.stereotype.Component;

@Component
public class ScholarRouteAssignmentMapper {

    private final RouteRepository routeRepository;
    private final ScholarRepository scholarRepository;

    public ScholarRouteAssignmentMapper(RouteRepository routeRepository, ScholarRepository scholarRepository) {
        this.routeRepository = routeRepository;
        this.scholarRepository = scholarRepository;
    }

    public ScholarRouteAssignment toEntity(ScholarRouteAssignmentRequest r) {
        ScholarRouteAssignment e = new ScholarRouteAssignment();
        e.setStartDate(r.startDate());
        e.setEndDate(r.endDate());
        e.setScholar(r.scholarId() == null ? null : scholarRepository.findById(r.scholarId())
                .orElseThrow(() -> new ResourceNotFoundException("Scholar not found with id: " + r.scholarId())));
        e.setRoute(r.routeId() == null ? null : routeRepository.findById(r.routeId())
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + r.routeId())));
        return e;
    }
}
