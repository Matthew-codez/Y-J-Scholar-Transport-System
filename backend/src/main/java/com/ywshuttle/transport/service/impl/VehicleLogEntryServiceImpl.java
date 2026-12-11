package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.repository.VehicleLogEntryRepository;
import com.ywshuttle.transport.service.VehicleLogEntryService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleLogEntryServiceImpl implements VehicleLogEntryService {
    private final VehicleLogEntryRepository repository;
    private final AccessPolicy policy;

    public VehicleLogEntryServiceImpl(VehicleLogEntryRepository repository, AccessPolicy policy) {
        this.repository = repository;
        this.policy = policy;
    }

    /** Admins see everything; drivers only see records that belong to them. */
    private boolean permitted(VehicleLogEntry e) {
        return !policy.restricted() || (policy.ownsVehicle(e.getVehicle()));
    }

    @Override
    public VehicleLogEntry createVehicleLogEntry(VehicleLogEntry entity) {
        if (!permitted(entity)) {
            throw new AccessDeniedException("You are not allowed to create records for another driver");
        }
        validate(entity);
        return repository.save(entity);
    }

    @Override
    public List<VehicleLogEntry> getAllVehicleLogEntrys() {
        return repository.findAll().stream().filter(this::permitted).toList();
    }

    @Override
    public Optional<VehicleLogEntry> getVehicleLogEntryById(Integer id) {
        return repository.findById(id).filter(this::permitted);
    }

    @Override
    public VehicleLogEntry updateVehicleLogEntry(Integer id, VehicleLogEntry entityDetails) {
        VehicleLogEntry entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLogEntry not found with id: " + id));
        if (!permitted(entity)) {
            throw new ResourceNotFoundException("VehicleLogEntry not found with id: " + id);
        }
        if (!permitted(entityDetails)) {
            throw new AccessDeniedException("You are not allowed to assign this record to another driver");
        }
        validate(entityDetails);
        entity.setDate(entityDetails.getDate());
        entity.setTime(entityDetails.getTime());
        entity.setOpeningKm(entityDetails.getOpeningKm());
        entity.setClosingKm(entityDetails.getClosingKm());
        entity.setTotalBusinessKm(entityDetails.getTotalBusinessKm());
        entity.setTotalPersonalKm(entityDetails.getTotalPersonalKm());
        entity.setVehicle(entityDetails.getVehicle());
        return repository.save(entity);
    }

    @Override
    public void deleteVehicleLogEntry(Integer id) {
        VehicleLogEntry entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLogEntry not found with id: " + id));
        repository.delete(entity);
    }

    private void validate(VehicleLogEntry e) {
        double distance = e.getClosingKm() - e.getOpeningKm();
        if (distance < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "closingKm must be greater than or equal to openingKm");
        }
        double personal = e.getTotalPersonalKm() == null ? 0 : e.getTotalPersonalKm();
        if (e.getTotalBusinessKm() + personal > distance + 0.01) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Business km plus personal km cannot exceed the distance travelled (closingKm - openingKm)");
        }
    }
}
