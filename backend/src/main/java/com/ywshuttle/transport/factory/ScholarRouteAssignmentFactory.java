package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.domain.ScholarRouteAssignment;

import java.time.LocalDate;

public class ScholarRouteAssignmentFactory {
    public static ScholarRouteAssignment createScholarRouteAssignment(Scholar scholar, Route route, LocalDate startDate, LocalDate endDate) {
        return new ScholarRouteAssignment(scholar, route, startDate, endDate);
    }
}
