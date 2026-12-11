package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.TripScholar;

public record TripScholarResponse(
        Integer tripScholarId,
        Integer scholarId,
        Integer routeId,
        Integer vehicleLogEntryId
) {
    public static TripScholarResponse from(TripScholar e) {
        return new TripScholarResponse(
                e.getTripScholarId(),
                e.getScholar() == null ? null : e.getScholar().getScholarId(),
                e.getRoute() == null ? null : e.getRoute().getRouteId(),
                e.getVehicleLogEntry() == null ? null : e.getVehicleLogEntry().getLogEntryId()
        );
    }
}
