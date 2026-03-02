package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateCreditorRequest;
import org.haba.habafx.dto.requests.PayCreditorRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CreditorResponse;
import org.haba.habafx.services.CreditorService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/creditors")
public class CreditorController {

    private final CreditorService creditorService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public CreditorController(CreditorService creditorService,
                              PermissionCheckService permissionCheckService) {
        this.creditorService = creditorService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CreditorResponse>>> getAllCreditors() {
        permissionCheckService.checkPermission("finance:payables:view");
        List<CreditorResponse> creditors = creditorService.getAllCreditors();
        return ResponseEntity.ok(ApiResponse.success(creditors));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CreditorResponse>> getCreditorById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:payables:view");
        CreditorResponse response = creditorService.getCreditorById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CreditorResponse>> createCreditor(
            @Valid @RequestBody CreateCreditorRequest request) {
        permissionCheckService.checkPermission("finance:payables:create");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        CreditorResponse response = creditorService.createCreditor(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Creditor created successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCreditor(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:payables:delete");
        creditorService.deleteCreditor(id);
        return ResponseEntity.ok(ApiResponse.success("Creditor deleted successfully", null));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<CreditorResponse>> payCreditor(
            @PathVariable Integer id,
            @Valid @RequestBody PayCreditorRequest request) {
        permissionCheckService.checkPermission("finance:payables:pay");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        CreditorResponse response = creditorService.payCreditor(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", response));
    }
}
