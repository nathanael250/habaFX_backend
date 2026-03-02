package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateExpenseCategoryRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.ExpenseCategoryResponse;
import org.haba.habafx.services.ExpenseCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expense-categories")
public class ExpenseCategoryController {

    private final ExpenseCategoryService expenseCategoryService;

    @Autowired
    public ExpenseCategoryController(ExpenseCategoryService expenseCategoryService) {
        this.expenseCategoryService = expenseCategoryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseCategoryResponse>> createExpenseCategory(
            @Valid @RequestBody CreateExpenseCategoryRequest request) {
        ExpenseCategoryResponse response = expenseCategoryService.createExpenseCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense category created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseCategoryResponse>> getExpenseCategoryById(@PathVariable Integer id) {
        ExpenseCategoryResponse response = expenseCategoryService.getExpenseCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseCategoryResponse>>> getAllExpenseCategories() {
        List<ExpenseCategoryResponse> categories = expenseCategoryService.getAllExpenseCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ExpenseCategoryResponse>>> getActiveExpenseCategories() {
        List<ExpenseCategoryResponse> categories = expenseCategoryService.getActiveExpenseCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}

