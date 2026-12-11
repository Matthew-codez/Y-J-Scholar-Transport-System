package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.VehicleMaintenance;
import java.math.BigDecimal;
import java.time.LocalDate;

public record VehicleMaintenanceResponse(
        Integer maintenanceId,
        LocalDate date,
        String type,
        BigDecimal cost,
        String description,
        Integer vehicleId
) {
    public static VehicleMaintenanceResponse from(VehicleMaintenance e) {
        return new VehicleMaintenanceResponse(
                e.getMaintenanceId(),
                e.getDate(),
                e.getType(),
                e.getCost(),
                e.getDescription(),
                e.getVehicle() == null ? null : e.getVehicle().getVehicleId()
        );
    }
}
