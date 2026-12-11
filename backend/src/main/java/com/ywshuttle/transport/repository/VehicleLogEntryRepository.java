package com.ywshuttle.transport.repository;

import com.ywshuttle.transport.domain.VehicleLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VehicleLogEntryRepository extends JpaRepository<VehicleLogEntry, Integer> {
    List<VehicleLogEntry> findByDateBetween(LocalDate from, LocalDate to);
}