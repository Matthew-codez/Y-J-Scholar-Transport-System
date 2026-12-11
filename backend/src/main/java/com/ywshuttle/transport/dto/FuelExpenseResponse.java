package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.FuelExpense;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FuelExpenseResponse(
        Integer expenseId,
        LocalDate date,
        BigDecimal cost,
        BigDecimal litres,
        Integer vehicleId
) {
    public static FuelExpenseResponse from(FuelExpense e) {
        return new FuelExpenseResponse(
                e.getExpenseId(),
                e.getDate(),
                e.getCost(),
                e.getLitres(),
                e.getVehicle() == null ? null : e.getVehicle().getVehicleId()
        );
    }
}
