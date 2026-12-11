package com.ywshuttle.transport.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

/** Request body for creating or updating a Attendance. Related records are referenced by id. */
public record AttendanceRequest(
        @NotNull LocalDate attendanceDate,
        @NotBlank @Size(max = 255) String status,
        LocalTime timeIn,
        LocalTime timeOut,
        @NotNull Integer driverId
) {}
