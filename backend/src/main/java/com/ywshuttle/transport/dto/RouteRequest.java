package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Request body for creating or updating a Route. Related records are referenced by id. */
public record RouteRequest(
        @NotBlank @Size(max = 255) String pickupArea,
        @NotBlank @Size(max = 255) String dropoffArea,
        @NotNull @PositiveOrZero BigDecimal monthlyFee,
        @NotNull @Positive Double distance
) {}
