package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.VehiclePermit;
import com.ywshuttle.transport.dto.VehiclePermitRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.VehicleRepository;
import org.springframework.stereotype.Component;

@Component
public class VehiclePermitMapper {

    private final VehicleRepository vehicleRepository;

    public VehiclePermitMapper(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehiclePermit toEntity(VehiclePermitRequest r) {
        VehiclePermit e = new VehiclePermit();
        e.setPermitNo(r.permitNo());
        e.setIssueDate(r.issueDate());
        e.setExpiryDate(r.expiryDate());
        e.setVehicle(r.vehicleId() == null ? null : vehicleRepository.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + r.vehicleId())));
        return e;
    }
}
