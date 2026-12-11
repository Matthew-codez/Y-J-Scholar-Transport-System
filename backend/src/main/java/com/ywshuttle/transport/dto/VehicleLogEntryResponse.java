package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import java.time.LocalDate;
import java.time.LocalTime;

public record VehicleLogEntryResponse(
        Integer logEntryId,
        LocalDate date,
        LocalTime time,
        Double openingKm,
        Double closingKm,
        Double totalBusinessKm,
        Double totalPersonalKm,
        Integer vehicleId
) {
    public static VehicleLogEntryResponse from(VehicleLogEntry e) {
        return new VehicleLogEntryResponse(
                e.getLogEntryId(),
                e.getDate(),
                e.getTime(),
                e.getOpeningKm(),
                e.getClosingKm(),
                e.getTotalBusinessKm(),
                e.getTotalPersonalKm(),
                e.getVehicle() == null ? null : e.getVehicle().getVehicleId()
        );
    }
}
