package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;

/** Request body for creating or updating a School. Related records are referenced by id. */
public record SchoolRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String schoolLocation
) {}
