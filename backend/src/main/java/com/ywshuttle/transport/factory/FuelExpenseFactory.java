package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.domain.Vehicle;

import java.time.LocalDate;

public class FuelExpenseFactory {
    public static FuelExpense createFuelExpense(LocalDate date, Double cost, Vehicle vehicle) {
        return new FuelExpense(date, cost, vehicle);
    }
}
