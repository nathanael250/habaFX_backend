package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateCurrencyRequest;
import org.haba.habafx.dto.requests.UpdateCurrencyRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CurrencyResponse;
import org.haba.habafx.services.CurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    @Autowired
    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CurrencyResponse>> createCurrency(
            @Valid @RequestBody CreateCurrencyRequest request) {
        CurrencyResponse response = currencyService.createCurrency(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Currency created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CurrencyResponse>> getCurrencyById(@PathVariable Integer id) {
        CurrencyResponse response = currencyService.getCurrencyById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CurrencyResponse>>> getAllCurrencies() {
        List<CurrencyResponse> currencies = currencyService.getAllCurrencies();
        return ResponseEntity.ok(ApiResponse.success(currencies));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<CurrencyResponse>>> getActiveCurrencies() {
        List<CurrencyResponse> currencies = currencyService.getActiveCurrencies();
        return ResponseEntity.ok(ApiResponse.success(currencies));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CurrencyResponse>> updateCurrency(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateCurrencyRequest request) {
        CurrencyResponse response = currencyService.updateCurrency(id, request);
        return ResponseEntity.ok(ApiResponse.success("Currency updated successfully", response));
    }
}

