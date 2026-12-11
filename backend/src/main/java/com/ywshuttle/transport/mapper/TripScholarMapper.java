package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.TripScholar;
import com.ywshuttle.transport.dto.TripScholarRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.RouteRepository;
import com.ywshuttle.transport.repository.ScholarRepository;
import com.ywshuttle.transport.repository.VehicleLogEntryRepository;
import org.springframework.stereotype.Component;

@Component
public class TripScholarMapper {

    private final RouteRepository routeRepository;
    private final ScholarRepository scholarRepository;
    private final VehicleLogEntryRepository vehicleLogEntryRepository;

    public TripScholarMapper(RouteRepository routeRepository, ScholarRepository scholarRepository, VehicleLogEntryRepository vehicleLogEntryRepository) {
        this.routeRepository = routeRepository;
        this.scholarRepository = scholarRepository;
        this.vehicleLogEntryRepository = vehicleLogEntryRepository;
    }

    public TripScholar toEntity(TripScholarRequest r) {
        TripScholar e = new TripScholar();
        e.setScholar(r.scholarId() == null ? null : scholarRepository.findById(r.scholarId())
                .orElseThrow(() -> new ResourceNotFoundException("Scholar not found with id: " + r.scholarId())));
        e.setRoute(r.routeId() == null ? null : routeRepository.findById(r.routeId())
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + r.routeId())));
        e.setVehicleLogEntry(r.vehicleLogEntryId() == null ? null : vehicleLogEntryRepository.findById(r.vehicleLogEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLogEntry not found with id: " + r.vehicleLogEntryId())));
        return e;
    }
}
