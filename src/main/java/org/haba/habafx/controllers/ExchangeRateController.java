package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateExchangeRateRequest;
import org.haba.habafx.dto.requests.UpdateExchangeRateRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.ExchangeRateResponse;
import org.haba.habafx.services.ExchangeRateService;
import org.haba.habafx.services.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/exchange-rates")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public ExchangeRateController(ExchangeRateService exchangeRateService,
                                 PermissionCheckService permissionCheckService) {
        this.exchangeRateService = exchangeRateService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExchangeRateResponse>>> getAllExchangeRates() {
        permissionCheckService.checkPermission("currency:exchange-rates:view");
        List<ExchangeRateResponse> rates = exchangeRateService.getAllExchangeRates();
        return ResponseEntity.ok(ApiResponse.success(rates));
    }

    @GetMapping("/currency/{currencyId}/active")
    public ResponseEntity<ApiResponse<ExchangeRateResponse>> getActiveRateForCurrency(@PathVariable Integer currencyId) {
        permissionCheckService.checkPermission("currency:exchange-rates:view");
        ExchangeRateResponse response = exchangeRateService.getActiveRateForCurrencyId(currencyId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/currency/code/{currencyCode}/active")
    public ResponseEntity<ApiResponse<ExchangeRateResponse>> getActiveRateForCurrencyCode(
            @PathVariable String currencyCode) {
        permissionCheckService.checkPermission("currency:exchange-rates:view");
        ExchangeRateResponse response = exchangeRateService.getActiveRateForCurrencyCode(currencyCode);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExchangeRateResponse>> getExchangeRateById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("currency:exchange-rates:view");
        ExchangeRateResponse response = exchangeRateService.getExchangeRateById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExchangeRateResponse>> createExchangeRate(
            @Valid @RequestBody CreateExchangeRateRequest request) {
        permissionCheckService.checkPermission("currency:exchange-rates:create");
        ExchangeRateResponse response = exchangeRateService.createExchangeRate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Exchange rate created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExchangeRateResponse>> updateExchangeRate(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> rawRequest) {
        permissionCheckService.checkPermission("currency:exchange-rates:update");
        
        // Handle effectiveTo null explicitly
        if (rawRequest.containsKey("effectiveTo") && rawRequest.get("effectiveTo") == null) {
            rawRequest.put("clearEffectiveTo", true);
        }
        
        // Convert map to UpdateExchangeRateRequest
        UpdateExchangeRateRequest request = new UpdateExchangeRateRequest();
        if (rawRequest.containsKey("buyRate")) {
            request.setBuyRate(new java.math.BigDecimal(rawRequest.get("buyRate").toString()));
        }
        if (rawRequest.containsKey("sellRate")) {
            request.setSellRate(new java.math.BigDecimal(rawRequest.get("sellRate").toString()));
        }
        if (rawRequest.containsKey("effectiveFrom")) {
            request.setEffectiveFrom(parseDateTime(rawRequest.get("effectiveFrom").toString()));
        }
        if (rawRequest.containsKey("effectiveTo") && rawRequest.get("effectiveTo") != null) {
            request.setEffectiveTo(parseDateTime(rawRequest.get("effectiveTo").toString()));
        }
        if (rawRequest.containsKey("clearEffectiveTo")) {
            request.setClearEffectiveTo((Boolean) rawRequest.get("clearEffectiveTo"));
        }
        if (rawRequest.containsKey("isActive")) {
            request.setIsActive((Boolean) rawRequest.get("isActive"));
        }
        
        ExchangeRateResponse response = exchangeRateService.updateExchangeRate(id, request);
        return ResponseEntity.ok(ApiResponse.success("Exchange rate updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExchangeRate(@PathVariable Integer id) {
        permissionCheckService.checkPermission("currency:exchange-rates:delete");
        exchangeRateService.deleteExchangeRate(id);
        return ResponseEntity.ok(ApiResponse.success("Exchange rate deleted successfully", null));
    }

    private java.time.LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            // Try parsing as ZonedDateTime first (handles ISO format with timezone)
            if (dateTimeStr.contains("Z") || dateTimeStr.contains("+") || (dateTimeStr.length() > 10 && dateTimeStr.substring(10).contains("-"))) {
                return java.time.ZonedDateTime.parse(dateTimeStr, java.time.format.DateTimeFormatter.ISO_DATE_TIME)
                        .toLocalDateTime();
            }
            // Try LocalDateTime parsing
            return java.time.LocalDateTime.parse(dateTimeStr, java.time.format.DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            throw new org.haba.habafx.exceptions.ValidationException("Invalid date format: " + dateTimeStr);
        }
    }
}
