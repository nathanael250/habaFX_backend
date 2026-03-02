package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.LockPeriodRequest;
import org.haba.habafx.dto.responses.AccountingPeriodResponse;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.services.AccountingPeriodService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounting-periods")
public class AccountingPeriodController {

    private final AccountingPeriodService accountingPeriodService;

    @Autowired
    public AccountingPeriodController(AccountingPeriodService accountingPeriodService) {
        this.accountingPeriodService = accountingPeriodService;
    }

    @PostMapping("/lock")
    public ResponseEntity<ApiResponse<AccountingPeriodResponse>> lockPeriod(
            @Valid @RequestBody LockPeriodRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        AccountingPeriodResponse response = accountingPeriodService.lockPeriod(request.getPeriod(), userId);
        return ResponseEntity.ok(ApiResponse.success("Period locked successfully", response));
    }

    @GetMapping("/{period}")
    public ResponseEntity<ApiResponse<AccountingPeriodResponse>> getPeriodByPeriod(@PathVariable String period) {
        AccountingPeriodResponse response = accountingPeriodService.getPeriodByPeriod(period);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountingPeriodResponse>>> getAllPeriods() {
        List<AccountingPeriodResponse> periods = accountingPeriodService.getAllPeriods();
        return ResponseEntity.ok(ApiResponse.success(periods));
    }

    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<AccountingPeriodResponse>>> getOpenPeriods() {
        List<AccountingPeriodResponse> periods = accountingPeriodService.getOpenPeriods();
        return ResponseEntity.ok(ApiResponse.success(periods));
    }
}


