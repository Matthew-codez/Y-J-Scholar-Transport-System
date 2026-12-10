package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.School;

public class SchoolFactory {
    public static School createSchool(String name, String schoolLocation) {
        return new School(name, schoolLocation);
    }
}
