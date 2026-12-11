package com.ywshuttle.transport.factory;

import java.math.BigDecimal;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.VehicleMaintenance;

import java.time.LocalDate;

public class VehicleMaintenanceFactory {
    public static VehicleMaintenance createVehicleMaintenance(LocalDate date, String type, BigDecimal cost, String description, Vehicle vehicle) {
        return new VehicleMaintenance(date, type, cost, description, vehicle);
    }
}
