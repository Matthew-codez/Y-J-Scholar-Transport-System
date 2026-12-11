package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Route;
import java.math.BigDecimal;

public record RouteResponse(
        Integer routeId,
        String pickupArea,
        String dropoffArea,
        BigDecimal monthlyFee,
        Double distance
) {
    public static RouteResponse from(Route e) {
        return new RouteResponse(
                e.getRouteId(),
                e.getPickupArea(),
                e.getDropoffArea(),
                e.getMonthlyFee(),
                e.getDistance()
        );
    }
}
