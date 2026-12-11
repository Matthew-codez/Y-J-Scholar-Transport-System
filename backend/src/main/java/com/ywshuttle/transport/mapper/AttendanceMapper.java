package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Attendance;
import com.ywshuttle.transport.dto.AttendanceRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.DriverRepository;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    private final DriverRepository driverRepository;

    public AttendanceMapper(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public Attendance toEntity(AttendanceRequest r) {
        Attendance e = new Attendance();
        e.setAttendanceDate(r.attendanceDate());
        e.setStatus(r.status());
        e.setTimeIn(r.timeIn());
        e.setTimeOut(r.timeOut());
        e.setDriver(r.driverId() == null ? null : driverRepository.findById(r.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + r.driverId())));
        return e;
    }
}
