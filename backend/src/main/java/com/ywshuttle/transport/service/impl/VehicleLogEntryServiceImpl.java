package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.repository.DriverRepository;
import com.ywshuttle.transport.repository.VehicleLogEntryRepository;
import com.ywshuttle.transport.service.VehicleLogEntryService;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.security.AccessPolicy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VehicleLogEntryServiceImpl implements VehicleLogEntryService {
    private final VehicleLogEntryRepository repository;
    private final DriverRepository drivers;
    private final AccessPolicy policy;

    public VehicleLogEntryServiceImpl(VehicleLogEntryRepository repository, DriverRepository drivers, AccessPolicy policy) {
        this.repository = repository;
        this.drivers = drivers;
        this.policy = policy;
    }

    /**
     * Admins see everything. A driver sees the trips they drove.
     * Older trips with no driver fall back to the vehicle's assigned driver.
     */
    private boolean permitted(VehicleLogEntry e) {
        if (!policy.restricted()) {
            return true;
        }
        if (e.getDriver() != null) {
            return policy.ownsDriver(e.getDriver());
        }
        return policy.ownsVehicle(e.getVehicle());
    }

    @Override
    public VehicleLogEntry createVehicleLogEntry(VehicleLogEntry entity) {
        if (policy.restricted() && !policy.ownsVehicle(entity.getVehicle())) {
            throw new AccessDeniedException("You are not allowed to create records for another driver");
        }
        entity.setDriver(chooseDriver(entity));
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
        if (policy.restricted() && !policy.ownsVehicle(entityDetails.getVehicle())) {
            throw new AccessDeniedException("You are not allowed to assign this record to another driver");
        }
        validate(entityDetails);
        entity.setDate(entityDetails.getDate());
        entity.setTime(entityDetails.getTime());
        entity.setFromArea(entityDetails.getFromArea());
        entity.setToArea(entityDetails.getToArea());
        entity.setOpeningKm(entityDetails.getOpeningKm());
        entity.setClosingKm(entityDetails.getClosingKm());
        entity.setTotalBusinessKm(entityDetails.getTotalBusinessKm());
        entity.setTotalPersonalKm(entityDetails.getTotalPersonalKm());
        entity.setVehicle(entityDetails.getVehicle());

        // Only an admin can change who drove the trip.
        if (!policy.restricted() && entityDetails.getDriver() != null) {
            entity.setDriver(entityDetails.getDriver());
        }
        if (entity.getDriver() == null) {
            entity.setDriver(chooseDriver(entityDetails));
        }
        return repository.save(entity);
    }

    @Override
    public void deleteVehicleLogEntry(Integer id) {
        VehicleLogEntry entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehicleLogEntry not found with id: " + id));
        repository.delete(entity);
    }

    @Override
    public List<VehicleLogEntry> searchVehicleLogEntries(Integer driverId, LocalDate from, LocalDate to, String area) {
        String typed = area == null ? "" : area.trim().toLowerCase();

        return repository.findAll().stream()
                .filter(this::permitted)
                .filter(e -> driverId == null || (e.getDriver() != null && driverId.equals(e.getDriver().getDriverId())))
                .filter(e -> from == null || !e.getDate().isBefore(from))
                .filter(e -> to == null || !e.getDate().isAfter(to))
                .filter(e -> typed.isEmpty() || containsText(e.getFromArea(), typed) || containsText(e.getToArea(), typed))
                .sorted((a, b) -> {
                    int byDate = b.getDate().compareTo(a.getDate());
                    if (byDate != 0) {
                        return byDate;
                    }
                    return b.getTime().compareTo(a.getTime());
                })
                .toList();
    }

    @Override
    public List<String> suggestAreas(String typed, int limit) {
        String search = typed == null ? "" : typed.trim().toLowerCase();
        int max = Math.max(1, Math.min(limit, 50));

        // The same area can be typed in different cases, so count it under one lower-case key.
        Map<String, Integer> counts = new HashMap<>();
        Map<String, String> display = new HashMap<>();

        for (VehicleLogEntry e : repository.findAll()) {
            if (!permitted(e)) {
                continue;
            }
            countArea(e.getFromArea(), counts, display);
            countArea(e.getToArea(), counts, display);
        }

        return counts.entrySet().stream()
                .filter(entry -> entry.getKey().contains(search))
                .sorted((a, b) -> {
                    int byCount = b.getValue().compareTo(a.getValue());
                    if (byCount != 0) {
                        return byCount;
                    }
                    return a.getKey().compareTo(b.getKey());
                })
                .limit(max)
                .map(entry -> display.get(entry.getKey()))
                .toList();
    }

    private static void countArea(String area, Map<String, Integer> counts, Map<String, String> display) {
        if (area == null || area.isBlank()) {
            return;
        }
        String key = area.trim().toLowerCase();
        counts.merge(key, 1, Integer::sum);
        display.putIfAbsent(key, area.trim());
    }

    private static boolean containsText(String value, String lowerCaseText) {
        return value != null && value.toLowerCase().contains(lowerCaseText);
    }

    /**
     * Works out who drove the trip.
     * A driver's trips always belong to that driver, whatever they send.
     * For an admin: the driver they chose, otherwise their own linked driver record (the owner),
     * otherwise the vehicle's usual driver.
     */
    private Driver chooseDriver(VehicleLogEntry entity) {
        Integer myDriverId = policy.currentDriverId();

        if (policy.restricted()) {
            if (myDriverId == null) {
                throw new AccessDeniedException("Your account is not linked to a driver");
            }
            return drivers.findById(myDriverId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + myDriverId));
        }

        if (entity.getDriver() != null) {
            return entity.getDriver();
        }
        if (myDriverId != null) {
            return drivers.findById(myDriverId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + myDriverId));
        }
        if (entity.getVehicle() != null && entity.getVehicle().getDriver() != null) {
            return entity.getVehicle().getDriver();
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "driverId is required: this vehicle has no usual driver");
    }

    private void validate(VehicleLogEntry e) {
        boolean hasOpening = e.getOpeningKm() != null;
        boolean hasClosing = e.getClosingKm() != null;

        if (hasOpening != hasClosing) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give both openingKm and closingKm, or neither");
        }
        if (!hasOpening) {
            return;
        }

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
