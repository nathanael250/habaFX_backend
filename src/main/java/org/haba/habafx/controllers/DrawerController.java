package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.CreateDrawerRequest;
import org.haba.habafx.dto.requests.UpdateDrawerRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.DrawerResponse;
import org.haba.habafx.services.DrawerService;
import org.haba.habafx.services.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/drawers")
public class DrawerController {

    private final DrawerService drawerService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public DrawerController(DrawerService drawerService, PermissionCheckService permissionCheckService) {
        this.drawerService = drawerService;
        this.permissionCheckService = permissionCheckService;
    }

    /**
     * Get all drawers.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DrawerResponse>>> getAllDrawers(
            @RequestParam(required = false) Boolean active) {
        permissionCheckService.checkPermission("operations:drawers:view");
        
        List<DrawerResponse> drawers;
        if (active != null && active) {
            drawers = drawerService.getActiveDrawers();
        } else {
            drawers = drawerService.getAllDrawers();
        }
        
        return ResponseEntity.ok(ApiResponse.success(drawers));
    }

    /**
     * Get drawer by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DrawerResponse>> getDrawerById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("operations:drawers:view");
        DrawerResponse response = drawerService.getDrawerById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get drawer by code.
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<DrawerResponse>> getDrawerByCode(@PathVariable String code) {
        permissionCheckService.checkPermission("operations:drawers:view");
        DrawerResponse response = drawerService.getDrawerByCode(code);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create a new drawer.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DrawerResponse>> createDrawer(
            @Valid @RequestBody CreateDrawerRequest request) {
        permissionCheckService.checkPermission("operations:drawers:create");
        DrawerResponse response = drawerService.createDrawer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Drawer created successfully", response));
    }

    /**
     * Update an existing drawer.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DrawerResponse>> updateDrawer(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateDrawerRequest request) {
        permissionCheckService.checkPermission("operations:drawers:update");
        DrawerResponse response = drawerService.updateDrawer(id, request);
        return ResponseEntity.ok(ApiResponse.success("Drawer updated successfully", response));
    }

    /**
     * Delete a drawer.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDrawer(@PathVariable Integer id) {
        permissionCheckService.checkPermission("operations:drawers:delete");
        drawerService.deleteDrawer(id);
        return ResponseEntity.ok(ApiResponse.success("Drawer deleted successfully", null));
    }
}
