package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.enums.*;
import jakarta.validation.constraints.*;

/** Request body for creating or updating a Driver. Related records are referenced by id. */
public record DriverRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String phoneNo,
        EmploymentStatus employmentStatus
) {}
