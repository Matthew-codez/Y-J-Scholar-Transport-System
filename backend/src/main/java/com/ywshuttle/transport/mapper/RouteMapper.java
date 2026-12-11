package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.dto.RouteRequest;
import org.springframework.stereotype.Component;

@Component
public class RouteMapper {

    public Route toEntity(RouteRequest r) {
        Route e = new Route();
        e.setPickupArea(r.pickupArea());
        e.setDropoffArea(r.dropoffArea());
        e.setMonthlyFee(r.monthlyFee());
        e.setDistance(r.distance());
        return e;
    }
}
