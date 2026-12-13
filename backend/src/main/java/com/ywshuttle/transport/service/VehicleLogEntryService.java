package com.ywshuttle.transport.service;

import com.ywshuttle.transport.domain.VehicleLogEntry;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleLogEntryService {
    VehicleLogEntry createVehicleLogEntry( VehicleLogEntry entity );

    List<VehicleLogEntry> getAllVehicleLogEntrys();

    Optional<VehicleLogEntry> getVehicleLogEntryById(Integer id);

    VehicleLogEntry updateVehicleLogEntry(Integer id, VehicleLogEntry entityDetails);

    void deleteVehicleLogEntry(Integer id);

    /** Trips filtered by driver, date range and/or an area name. Any filter can be null. Newest first. */
    List<VehicleLogEntry> searchVehicleLogEntries(Integer driverId, LocalDate from, LocalDate to, String area);

    /** Area names for the "from" and "to" boxes, most used first. Optionally filtered by what was typed. */
    List<String> suggestAreas(String typed, int limit);
}
