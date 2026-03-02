package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.AssignRolesRequest;
import org.haba.habafx.dto.requests.CreateUserRequest;
import org.haba.habafx.dto.requests.UpdateUserRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.CurrentUserResponse;
import org.haba.habafx.dto.responses.RoleResponse;
import org.haba.habafx.dto.responses.UserResponse;
import org.haba.habafx.utils.SecurityUtils;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.services.UserRoleService;
import org.haba.habafx.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public UserController(UserService userService,
                         UserRoleService userRoleService,
                         PermissionCheckService permissionCheckService) {
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        permissionCheckService.checkPermission("admin:users:view");
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("admin:users:view");
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        permissionCheckService.checkPermission("admin:users:create");
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", response));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateUserRequest request) {
        permissionCheckService.checkPermission("admin:users:update");
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", response));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        permissionCheckService.checkPermission("admin:users:delete");
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @GetMapping("/users/{id}/roles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getUserRoles(@PathVariable Integer id) {
        permissionCheckService.checkPermission("admin:users:view");
        List<RoleResponse> roles = userRoleService.getUserRoles(id);
        return ResponseEntity.ok(ApiResponse.success(roles));
    }

    @PostMapping("/users/{id}/roles")
    public ResponseEntity<ApiResponse<UserResponse>> assignRolesToUser(
            @PathVariable Integer id,
            @Valid @RequestBody AssignRolesRequest request) {
        permissionCheckService.checkPermission("admin:users:update");
        Set<Integer> roleIds = new HashSet<>(request.getRoleIds());
        userRoleService.assignRolesToUser(id, roleIds);
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Roles assigned successfully", response));
    }

    @DeleteMapping("/users/{userId}/roles/{roleId}")
    public ResponseEntity<ApiResponse<UserResponse>> removeRoleFromUser(
            @PathVariable Integer userId,
            @PathVariable Integer roleId) {
        permissionCheckService.checkPermission("admin:users:update");
        userRoleService.removeRoleFromUser(userId, roleId);
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("Role removed successfully", response));
    }

    @GetMapping("/user-role-assignments")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUserRoleAssignments() {
        permissionCheckService.checkPermission("admin:users:view");
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserResponse>> getCurrentUser() {
        org.haba.habafx.entities.User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        CurrentUserResponse response = new CurrentUserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setIsSuperAdmin(user.getIsSuperAdmin());
        response.setIsActive(user.getIsActive());

        // Get user roles
        List<RoleResponse> roles = userRoleService.getUserRoles(user.getId());
        response.setRoles(new HashSet<>(roles));

        // Get user permissions
        Set<String> permissions = userRoleService.getUserPermissions(user.getId());
        response.setPermissions(permissions);

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
