package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.VehiclePermit;
import java.time.LocalDate;

public record VehiclePermitResponse(
        Integer permitId,
        String permitNo,
        LocalDate issueDate,
        LocalDate expiryDate,
        Integer vehicleId
) {
    public static VehiclePermitResponse from(VehiclePermit e) {
        return new VehiclePermitResponse(
                e.getPermitId(),
                e.getPermitNo(),
                e.getIssueDate(),
                e.getExpiryDate(),
                e.getVehicle() == null ? null : e.getVehicle().getVehicleId()
        );
    }
}
