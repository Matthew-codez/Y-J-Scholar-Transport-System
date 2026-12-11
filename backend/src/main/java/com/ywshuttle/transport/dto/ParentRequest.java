package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;

/** Request body for creating or updating a Parent. Related records are referenced by id. */
public record ParentRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String phoneNo,
        @NotBlank @Size(max = 255) @Email String email
) {}
