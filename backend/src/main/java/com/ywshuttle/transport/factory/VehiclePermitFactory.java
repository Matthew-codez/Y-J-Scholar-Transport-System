package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.VehiclePermit;

import java.time.LocalDate;

public class VehiclePermitFactory {
    public static VehiclePermit createVehiclePermit(Integer permitNo, LocalDate issueDate, LocalDate expiryDate, Vehicle vehicle) {
        return new VehiclePermit(permitNo, issueDate, expiryDate, vehicle);
    }
}
