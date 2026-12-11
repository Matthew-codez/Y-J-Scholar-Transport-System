package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Request body for creating or updating a VehiclePermit. Related records are referenced by id. */
public record VehiclePermitRequest(
        @NotBlank @Size(max = 255) String permitNo,
        LocalDate issueDate,
        LocalDate expiryDate,
        @NotNull Integer vehicleId
) {}
