package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CashMovementRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CashMovementResponse;
import org.haba.habafx.services.CashMovementService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cash-movements")
public class CashMovementController {

    private final CashMovementService cashMovementService;

    @Autowired
    public CashMovementController(CashMovementService cashMovementService) {
        this.cashMovementService = cashMovementService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CashMovementResponse>> createCashMovement(
            @Valid @RequestBody CashMovementRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        CashMovementResponse response = cashMovementService.createCashMovement(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cash movement recorded successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CashMovementResponse>> getCashMovementById(@PathVariable Integer id) {
        CashMovementResponse response = cashMovementService.getCashMovementById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/drawer/{drawerId}")
    public ResponseEntity<ApiResponse<List<CashMovementResponse>>> getDrawerMovements(
            @PathVariable Integer drawerId) {
        List<CashMovementResponse> movements = cashMovementService.getDrawerMovements(drawerId);
        return ResponseEntity.ok(ApiResponse.success(movements));
    }
}


