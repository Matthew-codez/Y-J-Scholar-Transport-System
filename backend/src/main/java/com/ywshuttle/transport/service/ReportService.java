package com.ywshuttle.transport.service;

import com.ywshuttle.transport.dto.ReportGroupBy;
import com.ywshuttle.transport.dto.UsageReportRow;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    /**
     * Kilometres (business and personal) and fuel spend between two dates, grouped by vehicle, driver or month.
     * vehicleId and driverId are optional filters. A driver is attributed through the vehicle they are assigned to.
     */
    List<UsageReportRow> usage(LocalDate from, LocalDate to, ReportGroupBy groupBy, Integer vehicleId, Integer driverId);
}
