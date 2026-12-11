package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.enums.*;
import jakarta.validation.constraints.*;

/** Request body for creating or updating a Vehicle. Related records are referenced by id. */
public record VehicleRequest(
        @NotBlank @Size(max = 255) String regNo,
        @NotNull @Positive Integer capacity,
        @NotBlank @Size(max = 255) String type,
        @NotNull VehicleStatus status,
        Integer driverId
) {}
