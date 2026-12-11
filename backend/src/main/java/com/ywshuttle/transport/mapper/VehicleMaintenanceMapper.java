package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.VehicleMaintenance;
import com.ywshuttle.transport.dto.VehicleMaintenanceRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.VehicleRepository;
import org.springframework.stereotype.Component;

@Component
public class VehicleMaintenanceMapper {

    private final VehicleRepository vehicleRepository;

    public VehicleMaintenanceMapper(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleMaintenance toEntity(VehicleMaintenanceRequest r) {
        VehicleMaintenance e = new VehicleMaintenance();
        e.setDate(r.date());
        e.setType(r.type());
        e.setCost(r.cost());
        e.setDescription(r.description());
        e.setVehicle(r.vehicleId() == null ? null : vehicleRepository.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + r.vehicleId())));
        return e;
    }
}
