package com.ywshuttle.transport.dto;

/** Links a login account to a Driver record. A null driverId removes the link. */
public record LinkDriverRequest(Integer driverId) {}
