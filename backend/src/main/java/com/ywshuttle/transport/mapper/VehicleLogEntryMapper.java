package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.dto.VehicleLogEntryRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.VehicleRepository;
import org.springframework.stereotype.Component;

@Component
public class VehicleLogEntryMapper {

    private final VehicleRepository vehicleRepository;

    public VehicleLogEntryMapper(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleLogEntry toEntity(VehicleLogEntryRequest r) {
        VehicleLogEntry e = new VehicleLogEntry();
        e.setDate(r.date());
        e.setTime(r.time());
        e.setOpeningKm(r.openingKm());
        e.setClosingKm(r.closingKm());
        e.setTotalBusinessKm(r.totalBusinessKm());
        e.setTotalPersonalKm(r.totalPersonalKm());
        e.setVehicle(r.vehicleId() == null ? null : vehicleRepository.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + r.vehicleId())));
        return e;
    }
}
