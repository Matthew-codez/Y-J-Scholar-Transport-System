package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Parent;

public record ParentResponse(
        Integer parentId,
        String name,
        String phoneNo,
        String email
) {
    public static ParentResponse from(Parent e) {
        return new ParentResponse(
                e.getParentId(),
                e.getName(),
                e.getPhoneNo(),
                e.getEmail()
        );
    }
}
