package org.haba.habafx.repositories;

import org.haba.habafx.entities.Expense;
import org.haba.habafx.entities.ExpenseCategory;
import org.haba.habafx.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Integer> {
    List<Expense> findByCategory(ExpenseCategory category);
    List<Expense> findByCreatedBy(User user);
    List<Expense> findByExpenseDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT e FROM Expense e WHERE e.expenseDate = :date")
    List<Expense> findByExpenseDate(@Param("date") LocalDate date);
}

