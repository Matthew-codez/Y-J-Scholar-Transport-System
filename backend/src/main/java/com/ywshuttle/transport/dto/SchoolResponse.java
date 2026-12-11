package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.School;

public record SchoolResponse(
        Integer schoolId,
        String name,
        String schoolLocation
) {
    public static SchoolResponse from(School e) {
        return new SchoolResponse(
                e.getSchoolId(),
                e.getName(),
                e.getSchoolLocation()
        );
    }
}
