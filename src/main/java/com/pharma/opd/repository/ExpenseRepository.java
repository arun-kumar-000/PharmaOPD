package com.pharma.opd.repository;

import com.pharma.opd.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByOrderByExpenseDateDesc();

    List<Expense> findByExpenseDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :start AND :end")
    Double sumByDateRange(LocalDate start, LocalDate end);
}
