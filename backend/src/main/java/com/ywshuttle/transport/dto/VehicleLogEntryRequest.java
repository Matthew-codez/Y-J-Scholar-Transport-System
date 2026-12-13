package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request body for creating or updating a trip (VehicleLogEntry).
 * Only fromArea, toArea, totalBusinessKm and vehicleId are needed.
 * date and time default to now. driverId is only used when an admin logs a trip for someone else;
 * a driver's trips always belong to that driver.
 */
public record VehicleLogEntryRequest(
        LocalDate date,
        LocalTime time,
        @NotBlank @Size(max = 100) String fromArea,
        @NotBlank @Size(max = 100) String toArea,
        @PositiveOrZero Double openingKm,
        @PositiveOrZero Double closingKm,
        @NotNull @PositiveOrZero Double totalBusinessKm,
        @PositiveOrZero Double totalPersonalKm,
        @NotNull Integer vehicleId,
        Integer driverId
) {}
