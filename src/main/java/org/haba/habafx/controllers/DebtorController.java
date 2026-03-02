package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateDebtorRequest;
import org.haba.habafx.dto.requests.PayDebtorRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.DebtorResponse;
import org.haba.habafx.services.DebtorService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/debtors")
public class DebtorController {

    private final DebtorService debtorService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public DebtorController(DebtorService debtorService,
                            PermissionCheckService permissionCheckService) {
        this.debtorService = debtorService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DebtorResponse>>> getAllDebtors() {
        permissionCheckService.checkPermission("finance:receivables:view");
        List<DebtorResponse> debtors = debtorService.getAllDebtors();
        return ResponseEntity.ok(ApiResponse.success(debtors));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DebtorResponse>> getDebtorById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:receivables:view");
        DebtorResponse response = debtorService.getDebtorById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DebtorResponse>> createDebtor(
            @Valid @RequestBody CreateDebtorRequest request) {
        permissionCheckService.checkPermission("finance:receivables:create");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        DebtorResponse response = debtorService.createDebtor(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Debtor created successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDebtor(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:receivables:delete");
        debtorService.deleteDebtor(id);
        return ResponseEntity.ok(ApiResponse.success("Debtor deleted successfully", null));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<DebtorResponse>> payDebtor(
            @PathVariable Integer id,
            @Valid @RequestBody PayDebtorRequest request) {
        permissionCheckService.checkPermission("finance:receivables:pay");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        DebtorResponse response = debtorService.payDebtor(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", response));
    }
}
