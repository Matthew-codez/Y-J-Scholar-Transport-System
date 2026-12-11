package com.ywshuttle.transport.service.impl;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.domain.VehicleLogEntry;
import com.ywshuttle.transport.dto.ReportGroupBy;
import com.ywshuttle.transport.dto.UsageReportRow;
import com.ywshuttle.transport.repository.FuelExpenseRepository;
import com.ywshuttle.transport.repository.VehicleLogEntryRepository;
import com.ywshuttle.transport.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReportServiceImpl implements ReportService {
    private final VehicleLogEntryRepository logEntries;
    private final FuelExpenseRepository fuelExpenses;

    public ReportServiceImpl(VehicleLogEntryRepository logEntries, FuelExpenseRepository fuelExpenses) {
        this.logEntries = logEntries;
        this.fuelExpenses = fuelExpenses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsageReportRow> usage(LocalDate from, LocalDate to, ReportGroupBy groupBy, Integer vehicleId, Integer driverId) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must not be after 'to'");
        }

        Map<String, Totals> rows = new TreeMap<>();

        for (VehicleLogEntry entry : logEntries.findByDateBetween(from, to)) {
            if (!matches(entry.getVehicle(), vehicleId, driverId)) {
                continue;
            }
            Totals t = rows.computeIfAbsent(key(groupBy, entry.getDate(), entry.getVehicle()), k -> new Totals());
            t.businessKm += entry.getTotalBusinessKm() == null ? 0 : entry.getTotalBusinessKm();
            t.personalKm += entry.getTotalPersonalKm() == null ? 0 : entry.getTotalPersonalKm();
            t.entries++;
        }

        for (FuelExpense fuel : fuelExpenses.findByDateBetween(from, to)) {
            if (!matches(fuel.getVehicle(), vehicleId, driverId)) {
                continue;
            }
            Totals t = rows.computeIfAbsent(key(groupBy, fuel.getDate(), fuel.getVehicle()), k -> new Totals());
            if (fuel.getCost() != null) {
                t.fuelCost = t.fuelCost.add(fuel.getCost());
            }
            if (fuel.getLitres() != null) {
                t.litres = t.litres.add(fuel.getLitres());
            }
        }

        return rows.entrySet().stream().map(e -> e.getValue().toRow(e.getKey())).toList();
    }

    private static boolean matches(Vehicle vehicle, Integer vehicleId, Integer driverId) {
        if (vehicleId == null && driverId == null) {
            return true;
        }
        if (vehicle == null) {
            return false;
        }
        if (vehicleId != null && !vehicleId.equals(vehicle.getVehicleId())) {
            return false;
        }
        return driverId == null
                || (vehicle.getDriver() != null && driverId.equals(vehicle.getDriver().getDriverId()));
    }

    private static String key(ReportGroupBy groupBy, LocalDate date, Vehicle vehicle) {
        return switch (groupBy) {
            case VEHICLE -> vehicle == null ? "Unknown vehicle" : vehicle.getRegNo();
            case DRIVER -> vehicle == null || vehicle.getDriver() == null ? "Unassigned" : vehicle.getDriver().getName();
            case MONTH -> YearMonth.from(date).toString();
        };
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private static final class Totals {
        double businessKm;
        double personalKm;
        int entries;
        BigDecimal fuelCost = BigDecimal.ZERO;
        BigDecimal litres = BigDecimal.ZERO;

        UsageReportRow toRow(String group) {
            return new UsageReportRow(group, round1(businessKm), round1(personalKm), round1(businessKm + personalKm),
                    fuelCost, litres, entries);
        }
    }
}
