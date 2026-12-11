package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Scholar;

public record ScholarResponse(
        Integer scholarId,
        String name,
        String pickupAddress,
        String dropoffAddress,
        String scholarStatus,
        Integer parentId,
        Integer schoolId,
        Integer routeId
) {
    public static ScholarResponse from(Scholar e) {
        return new ScholarResponse(
                e.getScholarId(),
                e.getName(),
                e.getPickupAddress(),
                e.getDropoffAddress(),
                e.getScholarStatus(),
                e.getParent() == null ? null : e.getParent().getParentId(),
                e.getSchool() == null ? null : e.getSchool().getSchoolId(),
                e.getRoute() == null ? null : e.getRoute().getRouteId()
        );
    }
}
