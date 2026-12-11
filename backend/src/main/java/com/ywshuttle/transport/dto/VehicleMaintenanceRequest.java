package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Request body for creating or updating a VehicleMaintenance. Related records are referenced by id. */
public record VehicleMaintenanceRequest(
        @NotNull LocalDate date,
        @NotBlank @Size(max = 255) String type,
        @NotNull @Positive BigDecimal cost,
        @Size(max = 255) String description,
        @NotNull Integer vehicleId
) {}
