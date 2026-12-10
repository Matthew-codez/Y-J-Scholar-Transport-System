package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Attendance;
import com.ywshuttle.transport.domain.Driver;

import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceFactory {
    public static Attendance createAttendance(LocalDate attendanceDate, String status, LocalTime timeIn, LocalTime timeOut, Driver driver) {
        return new Attendance(attendanceDate, status, timeIn, timeOut, driver);
    }
}
