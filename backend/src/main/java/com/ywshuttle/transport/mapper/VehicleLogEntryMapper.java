package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.dto.VehicleLogEntryRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.DriverRepository;
import com.ywshuttle.transport.repository.VehicleRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Component
public class VehicleLogEntryMapper {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    public VehicleLogEntryMapper(VehicleRepository vehicleRepository, DriverRepository driverRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
    }

    public VehicleLogEntry toEntity(VehicleLogEntryRequest r) {
        VehicleLogEntry e = new VehicleLogEntry();
        e.setDate(r.date() == null ? LocalDate.now() : r.date());
        e.setTime(r.time() == null ? LocalTime.now().truncatedTo(ChronoUnit.SECONDS) : r.time());
        e.setFromArea(r.fromArea().trim());
        e.setToArea(r.toArea().trim());
        e.setOpeningKm(r.openingKm());
        e.setClosingKm(r.closingKm());
        e.setTotalBusinessKm(r.totalBusinessKm());
        e.setTotalPersonalKm(r.totalPersonalKm());
        e.setVehicle(r.vehicleId() == null ? null : vehicleRepository.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + r.vehicleId())));
        e.setDriver(r.driverId() == null ? null : driverRepository.findById(r.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + r.driverId())));
        return e;
    }
}
