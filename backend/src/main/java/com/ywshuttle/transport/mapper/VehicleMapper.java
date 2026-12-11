package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.dto.VehicleRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.DriverRepository;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    private final DriverRepository driverRepository;

    public VehicleMapper(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public Vehicle toEntity(VehicleRequest r) {
        Vehicle e = new Vehicle();
        e.setRegNo(r.regNo());
        e.setCapacity(r.capacity());
        e.setType(r.type());
        e.setStatus(r.status());
        e.setDriver(r.driverId() == null ? null : driverRepository.findById(r.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + r.driverId())));
        return e;
    }
}
