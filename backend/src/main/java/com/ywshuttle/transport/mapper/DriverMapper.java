package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.dto.DriverRequest;
import org.springframework.stereotype.Component;

@Component
public class DriverMapper {

    public Driver toEntity(DriverRequest r) {
        Driver e = new Driver();
        e.setName(r.name());
        e.setPhoneNo(r.phoneNo());
        e.setEmploymentStatus(r.employmentStatus());
        return e;
    }
}
