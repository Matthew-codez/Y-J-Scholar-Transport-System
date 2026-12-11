package com.ywshuttle.transport.controller;

import com.ywshuttle.transport.dto.ReportGroupBy;
import com.ywshuttle.transport.dto.UsageReportRow;
import com.ywshuttle.transport.helper.ApiResponse;
import com.ywshuttle.transport.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Reports. Restricted to ADMIN by the /api/** default rule in SecurityConfig. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    /**
     * GET /api/reports/usage?groupBy=VEHICLE|DRIVER|MONTH&from=2026-11-01&to=2026-11-30&vehicleId=1&driverId=2
     * Defaults: groupBy=VEHICLE, from/to = the current month.
     */
    @GetMapping("/usage")
    public ResponseEntity<ApiResponse<List<UsageReportRow>>> usage(
            @RequestParam(defaultValue = "VEHICLE") ReportGroupBy groupBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Integer vehicleId,
            @RequestParam(required = false) Integer driverId) {
        LocalDate today = LocalDate.now();
        LocalDate start = from != null ? from : today.withDayOfMonth(1);
        LocalDate end = to != null ? to : today.withDayOfMonth(today.lengthOfMonth());
        return ResponseEntity.ok(ApiResponse.success("Usage report generated successfully",
                service.usage(start, end, groupBy, vehicleId, driverId)));
    }
}
