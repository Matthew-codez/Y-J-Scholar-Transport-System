package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.enums.VehicleStatus;

public class VehicleFactory {
    public static Vehicle createVehicle(Integer regNo, Integer capacity, String type, VehicleStatus status, Driver driver) {
        return new Vehicle(regNo, capacity, type, status, driver);
    }
}
