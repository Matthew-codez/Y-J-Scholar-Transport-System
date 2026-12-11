package com.ywshuttle.transport.factory;

import java.math.BigDecimal;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.domain.Vehicle;

import java.time.LocalDate;

public class FuelExpenseFactory {
    public static FuelExpense createFuelExpense(LocalDate date, BigDecimal cost, Vehicle vehicle) {
        return new FuelExpense(date, cost, vehicle);
    }
}
