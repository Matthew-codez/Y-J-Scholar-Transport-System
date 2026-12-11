package com.ywshuttle.transport.dto;

import java.math.BigDecimal;

/**
 * One line of a usage report.
 * group      - vehicle registration, driver name or month (yyyy-MM), depending on the grouping
 * logEntries - number of log entries that contributed to this line
 */
public record UsageReportRow(
        String group,
        double businessKm,
        double personalKm,
        double totalKm,
        BigDecimal fuelCost,
        BigDecimal litres,
        int logEntries
) {}
