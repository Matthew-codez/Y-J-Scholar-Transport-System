package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Request body for creating or updating a ScholarRouteAssignment. Related records are referenced by id. */
public record ScholarRouteAssignmentRequest(
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull Integer scholarId,
        @NotNull Integer routeId
) {}
