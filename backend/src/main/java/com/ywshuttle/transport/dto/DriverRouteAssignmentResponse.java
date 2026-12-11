package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.DriverRouteAssignment;
import java.time.LocalDate;

public record DriverRouteAssignmentResponse(
        Integer assignmentId,
        LocalDate startDate,
        LocalDate endDate,
        Integer driverId,
        Integer routeId
) {
    public static DriverRouteAssignmentResponse from(DriverRouteAssignment e) {
        return new DriverRouteAssignmentResponse(
                e.getAssignmentId(),
                e.getStartDate(),
                e.getEndDate(),
                e.getDriver() == null ? null : e.getDriver().getDriverId(),
                e.getRoute() == null ? null : e.getRoute().getRouteId()
        );
    }
}
