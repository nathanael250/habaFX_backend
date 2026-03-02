package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.AdjustDrawerRequest;
import org.haba.habafx.dto.requests.CloseDrawerRequest;
import org.haba.habafx.dto.requests.OpenCashDrawerRequest;
import org.haba.habafx.dto.requests.TransferDrawerRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CashDrawerResponse;
import org.haba.habafx.dto.responses.DrawerOpeningSuggestionResponse;
import org.haba.habafx.dto.responses.TransferResponse;
import org.haba.habafx.services.CashDrawerService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cash-drawers")
public class CashDrawerController {

    private final CashDrawerService cashDrawerService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public CashDrawerController(CashDrawerService cashDrawerService,
                               PermissionCheckService permissionCheckService) {
        this.cashDrawerService = cashDrawerService;
        this.permissionCheckService = permissionCheckService;
    }

    /**
     * Get opening suggestions for a drawer (vault balances, default floats, previous day closing).
     * Can be used by supervisor to see suggested amounts before opening.
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse<DrawerOpeningSuggestionResponse>> getOpeningSuggestions(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false, defaultValue = "false") Boolean carryForwardEnabled) {
        Integer targetUserId = userId != null ? userId : SecurityUtils.getCurrentUserId();
        if (targetUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        DrawerOpeningSuggestionResponse response = cashDrawerService.getOpeningSuggestions(
            targetUserId, carryForwardEnabled);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Open drawer for a user (can be called by supervisor for cashier, or by cashier for themselves).
     */
    @PostMapping("/open")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> openDrawer(
            @Valid @RequestBody OpenCashDrawerRequest request,
            @RequestParam(required = false) Integer userId) {
        Integer targetUserId = userId != null ? userId : SecurityUtils.getCurrentUserId();
        if (targetUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        Integer currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        // If opening for another user, require supervisor permission
        if (!targetUserId.equals(currentUserId)) {
            permissionCheckService.checkPermission("operations:drawers:open");
        }
        
        CashDrawerResponse response = cashDrawerService.openDrawer(request, targetUserId, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Drawer opened successfully", response));
    }

    /**
     * Submit drawer for closing (cashier action). Drawer status changes to PENDING_APPROVAL.
     */
    @PostMapping("/{id}/submit-close")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> submitDrawerForClosing(
            @PathVariable Integer id,
            @Valid @RequestBody CloseDrawerRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        CashDrawerResponse response = cashDrawerService.submitDrawerForClosing(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Drawer submitted for closing", response));
    }

    /**
     * Approve drawer closing (supervisor action). Drawer status changes to CLOSED.
     */
    @PostMapping("/{id}/approve-close")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> approveDrawerClosing(
            @PathVariable Integer id,
            @RequestParam(required = false) String note) {
        permissionCheckService.checkPermission("operations:drawers:approve-close");
        
        Integer supervisorId = SecurityUtils.getCurrentUserId();
        if (supervisorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        CashDrawerResponse response = cashDrawerService.approveDrawerClosing(id, supervisorId, note);
        return ResponseEntity.ok(ApiResponse.success("Drawer closing approved", response));
    }

    /**
     * Reject drawer closing (supervisor action). Drawer status returns to OPEN.
     */
    @PostMapping("/{id}/reject-close")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> rejectDrawerClosing(
            @PathVariable Integer id,
            @RequestParam String reason,
            @RequestParam(required = false) String note) {
        permissionCheckService.checkPermission("operations:drawers:approve-close");
        
        Integer supervisorId = SecurityUtils.getCurrentUserId();
        if (supervisorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        CashDrawerResponse response = cashDrawerService.rejectDrawerClosing(id, supervisorId, reason, note);
        return ResponseEntity.ok(ApiResponse.success("Drawer closing rejected", response));
    }

    /**
     * Close drawer directly without approval workflow.
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> closeDrawer(
            @PathVariable Integer id,
            @Valid @RequestBody CloseDrawerRequest request) {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        CashDrawerResponse response = cashDrawerService.closeDrawer(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Drawer closed successfully", response));
    }

    /**
     * Adjust drawer balance (supervisor action).
     */
    @PostMapping("/{id}/adjust")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> adjustDrawerBalance(
            @PathVariable Integer id,
            @Valid @RequestBody AdjustDrawerRequest request) {
        permissionCheckService.checkPermission("operations:drawers:adjust");
        
        Integer supervisorId = SecurityUtils.getCurrentUserId();
        if (supervisorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        CashDrawerResponse response = cashDrawerService.adjustDrawerBalance(id, supervisorId, request);
        return ResponseEntity.ok(ApiResponse.success("Drawer balance adjusted", response));
    }

    /**
     * Transfer cash between drawers or to/from vault.
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponse>> transferBetweenDrawers(
            @Valid @RequestBody TransferDrawerRequest request) {
        permissionCheckService.checkPermission("operations:drawers:transfer");
        
        Integer supervisorId = SecurityUtils.getCurrentUserId();
        if (supervisorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        TransferResponse response = cashDrawerService.transferBetweenDrawers(supervisorId, request);
        return ResponseEntity.ok(ApiResponse.success("Transfer completed", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> getDrawerById(@PathVariable Integer id) {
        CashDrawerResponse response = cashDrawerService.getDrawerById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CashDrawerResponse>>> getUserDrawers(@PathVariable Integer userId) {
        List<CashDrawerResponse> drawers = cashDrawerService.getUserDrawers(userId);
        return ResponseEntity.ok(ApiResponse.success(drawers));
    }

    /**
     * Get all drawers (all statuses).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CashDrawerResponse>>> getAllDrawers() {
        permissionCheckService.checkPermission("operations:drawers:view");
        List<CashDrawerResponse> drawers = cashDrawerService.getAllDrawers();
        return ResponseEntity.ok(ApiResponse.success(drawers));
    }

    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<CashDrawerResponse>>> getOpenDrawers() {
        permissionCheckService.checkPermission("operations:drawers:view");
        List<CashDrawerResponse> drawers = cashDrawerService.getOpenDrawers();
        return ResponseEntity.ok(ApiResponse.success(drawers));
    }

    /**
     * Get current user's open drawer.
     * Returns 200 OK with null data if no drawer is open (not an error condition).
     */
    @GetMapping("/me/open")
    public ResponseEntity<ApiResponse<CashDrawerResponse>> getMyOpenDrawer() {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        java.util.Optional<CashDrawerResponse> response = cashDrawerService.getMyOpenDrawer(userId);
        if (response.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(response.get()));
        } else {
            return ResponseEntity.ok(ApiResponse.success("No open drawer found for current user", null));
        }
    }
}
