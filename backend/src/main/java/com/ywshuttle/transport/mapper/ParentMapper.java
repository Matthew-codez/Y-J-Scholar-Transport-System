package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Parent;
import com.ywshuttle.transport.dto.ParentRequest;
import org.springframework.stereotype.Component;

@Component
public class ParentMapper {

    public Parent toEntity(ParentRequest r) {
        Parent e = new Parent();
        e.setName(r.name());
        e.setPhoneNo(r.phoneNo());
        e.setEmail(r.email());
        return e;
    }
}
