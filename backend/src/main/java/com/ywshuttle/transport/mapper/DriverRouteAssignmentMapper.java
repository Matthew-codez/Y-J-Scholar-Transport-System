package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.DriverRouteAssignment;
import com.ywshuttle.transport.dto.DriverRouteAssignmentRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.DriverRepository;
import com.ywshuttle.transport.repository.RouteRepository;
import org.springframework.stereotype.Component;

@Component
public class DriverRouteAssignmentMapper {

    private final DriverRepository driverRepository;
    private final RouteRepository routeRepository;

    public DriverRouteAssignmentMapper(DriverRepository driverRepository, RouteRepository routeRepository) {
        this.driverRepository = driverRepository;
        this.routeRepository = routeRepository;
    }

    public DriverRouteAssignment toEntity(DriverRouteAssignmentRequest r) {
        DriverRouteAssignment e = new DriverRouteAssignment();
        e.setStartDate(r.startDate());
        e.setEndDate(r.endDate());
        e.setDriver(r.driverId() == null ? null : driverRepository.findById(r.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + r.driverId())));
        e.setRoute(r.routeId() == null ? null : routeRepository.findById(r.routeId())
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + r.routeId())));
        return e;
    }
}
