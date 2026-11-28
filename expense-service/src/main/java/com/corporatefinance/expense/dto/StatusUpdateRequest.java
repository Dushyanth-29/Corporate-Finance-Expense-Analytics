package com.corporatefinance.expense.dto;

import com.corporatefinance.expense.model.ExpenseStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull ExpenseStatus status) {
}
