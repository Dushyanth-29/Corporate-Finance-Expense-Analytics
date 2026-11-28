package com.corporatefinance.expense.dto;

import com.corporatefinance.expense.model.Expense;
import com.corporatefinance.expense.model.ExpenseStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ExpenseResponse(Long id, String title, String description, BigDecimal amount,
                              String category, LocalDate expenseDate, ExpenseStatus status,
                              String createdBy, Instant createdAt) {

    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(e.getId(), e.getTitle(), e.getDescription(), e.getAmount(),
                e.getCategory(), e.getExpenseDate(), e.getStatus(), e.getCreatedBy(), e.getCreatedAt());
    }
}
