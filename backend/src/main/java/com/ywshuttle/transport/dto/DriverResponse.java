package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.enums.*;

public record DriverResponse(
        Integer driverId,
        String name,
        String phoneNo,
        EmploymentStatus employmentStatus
) {
    public static DriverResponse from(Driver e) {
        return new DriverResponse(
                e.getDriverId(),
                e.getName(),
                e.getPhoneNo(),
                e.getEmploymentStatus()
        );
    }
}
