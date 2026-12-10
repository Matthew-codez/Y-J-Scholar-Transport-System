package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.enums.EmploymentStatus;

public class DriverFactory {
    public static Driver createDriver(String name, String phoneNo, EmploymentStatus employmentStatus) {
        return new Driver(name, phoneNo, employmentStatus);
    }
}
