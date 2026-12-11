package com.ywshuttle.transport.repository;

import com.ywshuttle.transport.domain.FuelExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FuelExpenseRepository extends JpaRepository<FuelExpense, Integer> {
    List<FuelExpense> findByDateBetween(LocalDate from, LocalDate to);
}
