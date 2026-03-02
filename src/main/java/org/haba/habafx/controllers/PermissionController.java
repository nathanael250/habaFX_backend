package org.haba.habafx.controllers;

import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.PermissionResponse;
import org.haba.habafx.entities.Permission;
import org.haba.habafx.repositories.PermissionRepository;
import org.haba.habafx.services.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {

    private final PermissionRepository permissionRepository;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public PermissionController(PermissionRepository permissionRepository,
                               PermissionCheckService permissionCheckService) {
        this.permissionRepository = permissionRepository;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getAllPermissions() {
        permissionCheckService.checkPermission("admin:permissions:view");
        List<PermissionResponse> permissions = permissionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(permissions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PermissionResponse>> getPermissionById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("admin:permissions:view");
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new org.haba.habafx.exceptions.ResourceNotFoundException("Permission", id));
        return ResponseEntity.ok(ApiResponse.success(mapToResponse(permission)));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<PermissionResponse>> getPermissionByCode(@PathVariable String code) {
        permissionCheckService.checkPermission("admin:permissions:view");
        Permission permission = permissionRepository.findByCode(code)
                .orElseThrow(() -> new org.haba.habafx.exceptions.ResourceNotFoundException(
                        String.format("Permission with code '%s' not found", code)));
        return ResponseEntity.ok(ApiResponse.success(mapToResponse(permission)));
    }

    private PermissionResponse mapToResponse(Permission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setId(permission.getId());
        response.setCode(permission.getCode());
        response.setName(permission.getName());
        response.setModule(permission.getModule());
        response.setResource(permission.getResource());
        response.setAction(permission.getAction());
        response.setDescription(permission.getDescription());
        response.setCreatedAt(permission.getCreatedAt());
        response.setUpdatedAt(permission.getUpdatedAt());
        return response;
    }
}
