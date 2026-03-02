package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateExpenseRequest;
import org.haba.habafx.dto.requests.UpdateExpenseRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.ExpenseResponse;
import org.haba.habafx.services.ExpenseService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public ExpenseController(ExpenseService expenseService,
                            PermissionCheckService permissionCheckService) {
        this.expenseService = expenseService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getAllExpenses() {
        permissionCheckService.checkPermission("finance:expenses:view");
        List<ExpenseResponse> expenses = expenseService.getAllExpenses();
        return ResponseEntity.ok(ApiResponse.success(expenses));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByDate(
            @PathVariable String date) {
        permissionCheckService.checkPermission("finance:expenses:view");
        LocalDate expenseDate = LocalDate.parse(date);
        List<ExpenseResponse> expenses = expenseService.getExpensesByDate(expenseDate);
        return ResponseEntity.ok(ApiResponse.success(expenses));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpensesByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        permissionCheckService.checkPermission("finance:expenses:view");
        List<ExpenseResponse> expenses = expenseService.getExpensesByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(expenses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:expenses:view");
        ExpenseResponse response = expenseService.getExpenseById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(
            @Valid @RequestBody CreateExpenseRequest request) {
        permissionCheckService.checkPermission("finance:expenses:create");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        ExpenseResponse response = expenseService.createExpense(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateExpenseRequest request) {
        permissionCheckService.checkPermission("finance:expenses:update");
        ExpenseResponse response = expenseService.updateExpense(id, request);
        return ResponseEntity.ok(ApiResponse.success("Expense updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:expenses:delete");
        expenseService.deleteExpense(id);
        return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
    }
}
