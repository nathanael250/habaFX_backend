package org.haba.habafx.controllers;

import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CashDrawerResponse;
import org.haba.habafx.services.CashDrawerService;
import org.haba.habafx.services.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/approvals")
public class ApprovalController {

    private final CashDrawerService cashDrawerService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public ApprovalController(CashDrawerService cashDrawerService,
                             PermissionCheckService permissionCheckService) {
        this.cashDrawerService = cashDrawerService;
        this.permissionCheckService = permissionCheckService;
    }

    /**
     * Get all pending approvals (drawers waiting for approval).
     * Currently supports drawer closing approvals.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CashDrawerResponse>>> getPendingApprovals() {
        permissionCheckService.checkPermission("admin:approvals:view");
        List<CashDrawerResponse> pendingDrawers = cashDrawerService.getPendingDrawerApprovals();
        return ResponseEntity.ok(ApiResponse.success(pendingDrawers));
    }

    /**
     * Get count of pending approvals.
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Integer>> getPendingApprovalsCount() {
        permissionCheckService.checkPermission("admin:approvals:view");
        List<CashDrawerResponse> pendingDrawers = cashDrawerService.getPendingDrawerApprovals();
        return ResponseEntity.ok(ApiResponse.success(pendingDrawers.size()));
    }
}
