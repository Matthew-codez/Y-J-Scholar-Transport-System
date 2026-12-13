package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import java.time.LocalDate;
import java.time.LocalTime;

public record VehicleLogEntryResponse(
        Integer logEntryId,
        LocalDate date,
        LocalTime time,
        String fromArea,
        String toArea,
        Double openingKm,
        Double closingKm,
        Double totalBusinessKm,
        Double totalPersonalKm,
        Double totalKm,
        Integer vehicleId,
        Integer driverId,
        String driverName
) {
    public static VehicleLogEntryResponse from(VehicleLogEntry e) {
        double business = e.getTotalBusinessKm() == null ? 0 : e.getTotalBusinessKm();
        double personal = e.getTotalPersonalKm() == null ? 0 : e.getTotalPersonalKm();
        return new VehicleLogEntryResponse(
                e.getLogEntryId(),
                e.getDate(),
                e.getTime(),
                e.getFromArea(),
                e.getToArea(),
                e.getOpeningKm(),
                e.getClosingKm(),
                e.getTotalBusinessKm(),
                e.getTotalPersonalKm(),
                business + personal,
                e.getVehicle() == null ? null : e.getVehicle().getVehicleId(),
                e.getDriver() == null ? null : e.getDriver().getDriverId(),
                e.getDriver() == null ? null : e.getDriver().getName()
        );
    }
}
