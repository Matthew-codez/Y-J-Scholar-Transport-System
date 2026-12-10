package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Parent;
import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.domain.Scholar;
import com.ywshuttle.transport.domain.School;

public class ScholarFactory {
    public static Scholar createScholar(String name, String pickupAddress, String dropoffAddress, String scholarStatus, Parent parent, School school, Route route) {
        return new Scholar(name, pickupAddress, dropoffAddress, scholarStatus, parent, school, route);
    }
}
