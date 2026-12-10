package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Route;

import java.math.BigDecimal;

public class RouteFactory {
    public static Route createRoute(String pickupArea, String dropoffArea, BigDecimal monthlyFee, Double distance) {
        return new Route(pickupArea, dropoffArea, monthlyFee, distance);
    }
}
