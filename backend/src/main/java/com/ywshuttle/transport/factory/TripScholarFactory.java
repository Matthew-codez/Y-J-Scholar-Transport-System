package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.domain.TripScholar;

public class TripScholarFactory {
    public static TripScholar createTripScholar(Scholar scholar, Route route) {
        return new TripScholar(scholar, route);
    }
}
