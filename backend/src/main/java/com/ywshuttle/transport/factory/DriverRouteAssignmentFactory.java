package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.DriverRouteAssignment;
import com.ywshuttle.transport.domain.Route;

import java.time.LocalDate;

public class DriverRouteAssignmentFactory {
    public static DriverRouteAssignment createDriverRouteAssignment(Driver driver, Route route, LocalDate startDate, LocalDate endDate) {
        return new DriverRouteAssignment(driver, route, startDate, endDate);
    }
}
