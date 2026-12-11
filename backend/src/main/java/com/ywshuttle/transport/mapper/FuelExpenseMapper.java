package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.FuelExpense;
import com.ywshuttle.transport.dto.FuelExpenseRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.VehicleRepository;
import org.springframework.stereotype.Component;

@Component
public class FuelExpenseMapper {

    private final VehicleRepository vehicleRepository;

    public FuelExpenseMapper(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public FuelExpense toEntity(FuelExpenseRequest r) {
        FuelExpense e = new FuelExpense();
        e.setDate(r.date());
        e.setCost(r.cost());
        e.setLitres(r.litres());
        e.setVehicle(r.vehicleId() == null ? null : vehicleRepository.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + r.vehicleId())));
        return e;
    }
}
