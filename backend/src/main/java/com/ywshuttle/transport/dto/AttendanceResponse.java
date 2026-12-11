package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Attendance;
import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceResponse(
        Integer attendanceId,
        LocalDate attendanceDate,
        String status,
        LocalTime timeIn,
        LocalTime timeOut,
        Integer driverId
) {
    public static AttendanceResponse from(Attendance e) {
        return new AttendanceResponse(
                e.getAttendanceId(),
                e.getAttendanceDate(),
                e.getStatus(),
                e.getTimeIn(),
                e.getTimeOut(),
                e.getDriver() == null ? null : e.getDriver().getDriverId()
        );
    }
}
