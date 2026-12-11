package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.enums.*;

public record VehicleResponse(
        Integer vehicleId,
        String regNo,
        Integer capacity,
        String type,
        VehicleStatus status,
        Integer driverId
) {
    public static VehicleResponse from(Vehicle e) {
        return new VehicleResponse(
                e.getVehicleId(),
                e.getRegNo(),
                e.getCapacity(),
                e.getType(),
                e.getStatus(),
                e.getDriver() == null ? null : e.getDriver().getDriverId()
        );
    }
}
