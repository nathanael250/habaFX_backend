package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateBankTransactionRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.BankTransactionResponse;
import org.haba.habafx.services.BankTransactionService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bank-transactions")
public class BankTransactionController {

    private final BankTransactionService bankTransactionService;

    @Autowired
    public BankTransactionController(BankTransactionService bankTransactionService) {
        this.bankTransactionService = bankTransactionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BankTransactionResponse>> createBankTransaction(
            @Valid @RequestBody CreateBankTransactionRequest request) {
        Integer createdById = SecurityUtils.getCurrentUserId();
        BankTransactionResponse response = bankTransactionService.createBankTransaction(request, createdById);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bank transaction created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BankTransactionResponse>> getBankTransactionById(@PathVariable Integer id) {
        BankTransactionResponse response = bankTransactionService.getBankTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/bank-account/{bankAccountId}")
    public ResponseEntity<ApiResponse<List<BankTransactionResponse>>> getTransactionsByBankAccount(
            @PathVariable Integer bankAccountId) {
        List<BankTransactionResponse> transactions = bankTransactionService.getTransactionsByBankAccount(bankAccountId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}

