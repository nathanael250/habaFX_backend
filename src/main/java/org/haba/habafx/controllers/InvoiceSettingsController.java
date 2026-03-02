package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.UpdateInvoiceSettingsRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.InvoiceSettingsResponse;
import org.haba.habafx.services.InvoiceSettingsService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/invoice-settings")
public class InvoiceSettingsController {

    private final InvoiceSettingsService invoiceSettingsService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public InvoiceSettingsController(InvoiceSettingsService invoiceSettingsService,
                                     PermissionCheckService permissionCheckService) {
        this.invoiceSettingsService = invoiceSettingsService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<InvoiceSettingsResponse>> getSettings() {
        permissionCheckService.checkPermission("administration:settings:view");
        InvoiceSettingsResponse response = invoiceSettingsService.getCurrentSettings();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceSettingsResponse>> getSettingsById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("administration:settings:view");
        InvoiceSettingsResponse response = invoiceSettingsService.getSettingsById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<InvoiceSettingsResponse>> updateSettings(
            @Valid @RequestBody UpdateInvoiceSettingsRequest request) {
        permissionCheckService.checkPermission("administration:settings:update");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        InvoiceSettingsResponse response = invoiceSettingsService.updateSettings(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Invoice settings updated successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceSettingsResponse>> updateSettingsById(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateInvoiceSettingsRequest request) {
        permissionCheckService.checkPermission("administration:settings:update");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        InvoiceSettingsResponse response = invoiceSettingsService.updateSettingsById(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Invoice settings updated successfully", response));
    }
}
