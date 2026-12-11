package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Request body for creating or updating a FuelExpense. Related records are referenced by id. */
public record FuelExpenseRequest(
        @NotNull LocalDate date,
        @NotNull @Positive BigDecimal cost,
        @Positive BigDecimal litres,
        @NotNull Integer vehicleId
) {}
