package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;

/** Request body for creating or updating a TripScholar. Related records are referenced by id. */
public record TripScholarRequest(
        @NotNull Integer scholarId,
        @NotNull Integer routeId,
        Integer vehicleLogEntryId
) {}
