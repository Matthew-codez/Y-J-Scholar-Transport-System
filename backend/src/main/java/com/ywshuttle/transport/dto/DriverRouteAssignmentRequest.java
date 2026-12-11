package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Request body for creating or updating a DriverRouteAssignment. Related records are referenced by id. */
public record DriverRouteAssignmentRequest(
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull Integer driverId,
        @NotNull Integer routeId
) {}
