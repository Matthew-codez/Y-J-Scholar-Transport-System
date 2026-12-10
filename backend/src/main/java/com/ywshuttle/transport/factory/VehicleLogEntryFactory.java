package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.VehicleLogEntry;

import java.time.LocalDate;
import java.time.LocalTime;

public class VehicleLogEntryFactory {
    public static VehicleLogEntry createVehicleLogEntry(LocalDate date, LocalTime time, Double openingKm, Double closingKm, Double totalBusinessKm, Double totalPersonalKm, Vehicle vehicle) {
        return new VehicleLogEntry(date, time, openingKm, closingKm, totalBusinessKm, totalPersonalKm, vehicle);
    }
}
