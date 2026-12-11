package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.ScholarRouteAssignment;
import java.time.LocalDate;

public record ScholarRouteAssignmentResponse(
        Integer assignmentId,
        LocalDate startDate,
        LocalDate endDate,
        Integer scholarId,
        Integer routeId
) {
    public static ScholarRouteAssignmentResponse from(ScholarRouteAssignment e) {
        return new ScholarRouteAssignmentResponse(
                e.getAssignmentId(),
                e.getStartDate(),
                e.getEndDate(),
                e.getScholar() == null ? null : e.getScholar().getScholarId(),
                e.getRoute() == null ? null : e.getRoute().getRouteId()
        );
    }
}
