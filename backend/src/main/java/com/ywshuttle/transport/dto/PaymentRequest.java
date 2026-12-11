package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Request body for creating or updating a Payment. Related records are referenced by id. */
public record PaymentRequest(
        @NotNull LocalDate paymentDate,
        @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(max = 255) String method,
        @NotBlank @Size(max = 255) String reference,
        @NotBlank @Size(max = 255) String status,
        @NotNull Integer parentId
) {}
