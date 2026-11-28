package com.corporatefinance.expense.repository;

import com.corporatefinance.expense.model.Expense;
import com.corporatefinance.expense.model.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByCategoryIgnoreCase(String category);
    List<Expense> findByStatus(ExpenseStatus status);
    List<Expense> findByCategoryIgnoreCaseAndStatus(String category, ExpenseStatus status);
}
