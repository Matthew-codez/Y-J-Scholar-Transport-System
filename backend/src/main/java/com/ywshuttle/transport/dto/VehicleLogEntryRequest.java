package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

/** Request body for creating or updating a VehicleLogEntry. Related records are referenced by id. */
public record VehicleLogEntryRequest(
        @NotNull LocalDate date,
        @NotNull LocalTime time,
        @NotNull @PositiveOrZero Double openingKm,
        @NotNull @PositiveOrZero Double closingKm,
        @NotNull @PositiveOrZero Double totalBusinessKm,
        @PositiveOrZero Double totalPersonalKm,
        @NotNull Integer vehicleId
) {}
