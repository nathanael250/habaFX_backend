package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.BuyCurrencyRequest;
import org.haba.habafx.dto.requests.SellCurrencyRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.FxTransactionResponse;
import org.haba.habafx.services.FxTransactionService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
public class FxTransactionController {

    private final FxTransactionService fxTransactionService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public FxTransactionController(FxTransactionService fxTransactionService,
                                   PermissionCheckService permissionCheckService) {
        this.fxTransactionService = fxTransactionService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FxTransactionResponse>>> getAllTransactions() {
        permissionCheckService.checkPermission("operations:transaction-history:view");
        List<FxTransactionResponse> transactions = fxTransactionService.getAllTransactions();
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FxTransactionResponse>> getTransactionById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("operations:transaction-history:view");
        FxTransactionResponse response = fxTransactionService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/buy")
    public ResponseEntity<ApiResponse<FxTransactionResponse>> buyCurrency(
            @Valid @RequestBody BuyCurrencyRequest request) {
        permissionCheckService.checkPermission("operations:transaction:buy");
        Integer cashierId = SecurityUtils.getCurrentUserId();
        if (cashierId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        FxTransactionResponse response = fxTransactionService.buyCurrency(request, cashierId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Buy transaction created successfully", response));
    }

    @PostMapping("/sell")
    public ResponseEntity<ApiResponse<FxTransactionResponse>> sellCurrency(
            @Valid @RequestBody SellCurrencyRequest request) {
        permissionCheckService.checkPermission("operations:transaction:sell");
        Integer cashierId = SecurityUtils.getCurrentUserId();
        if (cashierId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        FxTransactionResponse response = fxTransactionService.sellCurrency(request, cashierId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sell transaction created successfully", response));
    }

    @GetMapping("/cashier/{cashierId}")
    public ResponseEntity<ApiResponse<List<FxTransactionResponse>>> getTransactionsByCashier(
            @PathVariable Integer cashierId) {
        permissionCheckService.checkPermission("operations:transaction-history:view");
        List<FxTransactionResponse> transactions = fxTransactionService.getTransactionsByCashier(cashierId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
