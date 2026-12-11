package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;

/** Request body for creating or updating a Scholar. Related records are referenced by id. */
public record ScholarRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String pickupAddress,
        @Size(max = 255) String dropoffAddress,
        @Size(max = 255) String scholarStatus,
        @NotNull Integer parentId,
        Integer schoolId,
        Integer routeId
) {}
