package com.corporatefinance.expense.controller;

import com.corporatefinance.expense.dto.ExpenseRequest;
import com.corporatefinance.expense.dto.ExpenseResponse;
import com.corporatefinance.expense.dto.StatusUpdateRequest;
import com.corporatefinance.expense.model.ExpenseStatus;
import com.corporatefinance.expense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@Valid @RequestBody ExpenseRequest request, Authentication auth) {
        return service.create(request, auth.getName());
    }

    @GetMapping
    public List<ExpenseResponse> list(@RequestParam(required = false) String category,
                                      @RequestParam(required = false) ExpenseStatus status) {
        return service.findAll(category, status);
    }

    @GetMapping("/{id}")
    public ExpenseResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(@PathVariable Long id, @Valid @RequestBody ExpenseRequest request) {
        return service.update(id, request);
    }

    /** ADMIN only (enforced in SecurityConfig). */
    @PatchMapping("/{id}/status")
    public ExpenseResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(id, request.status());
    }

    /** ADMIN only (enforced in SecurityConfig). */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
