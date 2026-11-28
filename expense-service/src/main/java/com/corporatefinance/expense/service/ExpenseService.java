package com.corporatefinance.expense.service;

import com.corporatefinance.expense.dto.ExpenseRequest;
import com.corporatefinance.expense.dto.ExpenseResponse;
import com.corporatefinance.expense.exception.ResourceNotFoundException;
import com.corporatefinance.expense.model.Expense;
import com.corporatefinance.expense.model.ExpenseStatus;
import com.corporatefinance.expense.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    // ---- CREATE ----
    public ExpenseResponse create(ExpenseRequest req, String username) {
        Expense e = new Expense();
        apply(e, req);
        e.setCreatedBy(username);
        e.setStatus(ExpenseStatus.PENDING);
        return ExpenseResponse.from(repository.save(e));
    }

    // ---- READ ----
    @Transactional(readOnly = true)
    public List<ExpenseResponse> findAll(String category, ExpenseStatus status) {
        List<Expense> result;
        boolean hasCategory = StringUtils.hasText(category);
        if (hasCategory && status != null) {
            result = repository.findByCategoryIgnoreCaseAndStatus(category, status);
        } else if (hasCategory) {
            result = repository.findByCategoryIgnoreCase(category);
        } else if (status != null) {
            result = repository.findByStatus(status);
        } else {
            result = repository.findAll();
        }
        return result.stream().map(ExpenseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse findById(Long id) {
        return ExpenseResponse.from(getOrThrow(id));
    }

    // ---- UPDATE ----
    public ExpenseResponse update(Long id, ExpenseRequest req) {
        Expense e = getOrThrow(id);
        apply(e, req);
        return ExpenseResponse.from(repository.save(e));
    }

    public ExpenseResponse updateStatus(Long id, ExpenseStatus status) {
        Expense e = getOrThrow(id);
        e.setStatus(status);
        return ExpenseResponse.from(repository.save(e));
    }

    // ---- DELETE ----
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Expense getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id " + id));
    }

    private void apply(Expense e, ExpenseRequest req) {
        e.setTitle(req.title());
        e.setDescription(req.description());
        e.setAmount(req.amount());
        e.setCategory(req.category());
        e.setExpenseDate(req.expenseDate());
    }
}
