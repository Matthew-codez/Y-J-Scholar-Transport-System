package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.School;
import com.ywshuttle.transport.dto.SchoolRequest;
import org.springframework.stereotype.Component;

@Component
public class SchoolMapper {

    public School toEntity(SchoolRequest r) {
        School e = new School();
        e.setName(r.name());
        e.setSchoolLocation(r.schoolLocation());
        return e;
    }
}
