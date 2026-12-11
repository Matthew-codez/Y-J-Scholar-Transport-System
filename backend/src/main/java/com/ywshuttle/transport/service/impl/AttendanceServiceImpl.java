package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.Attendance;
import com.ywshuttle.transport.repository.AttendanceRepository;
import com.ywshuttle.transport.service.AttendanceService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceRepository repository;
    private final AccessPolicy policy;

    public AttendanceServiceImpl(AttendanceRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(Attendance e) {
        return !policy.restricted() || (policy.ownsDriver(e.getDriver()));
    }

    @Override
    public Attendance createAttendance(Attendance entity) {
        if (!permitted(entity)) {
            throw new AccessDeniedException("You are not allowed to create records for another driver");
        }
        return repository.save(entity);
    }

    @Override
    public List<Attendance> getAllAttendances() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<Attendance> getAttendanceById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public Attendance updateAttendance(Integer id, Attendance entityDetails) {
        Attendance entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id: " + id));
        if (!permitted(entity)) {
            throw new ResourceNotFoundException("Attendance not found with id: " + id);
        }
        if (!permitted(entityDetails)) {
            throw new AccessDeniedException("You are not allowed to assign this record to another driver");
        }
        entity.setAttendanceDate(entityDetails.getAttendanceDate());
        entity.setStatus(entityDetails.getStatus());
        entity.setTimeIn(entityDetails.getTimeIn());
        entity.setTimeOut(entityDetails.getTimeOut());
        entity.setDriver(entityDetails.getDriver());
        return repository.save(entity);
    }

    @Override
    public void deleteAttendance(Integer id) {
        Attendance entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id: " + id));
        repository.delete(entity);
    }
}
