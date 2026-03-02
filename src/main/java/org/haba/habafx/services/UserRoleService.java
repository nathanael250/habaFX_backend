package org.haba.habafx.services;

import org.haba.habafx.dto.responses.PermissionResponse;
import org.haba.habafx.dto.responses.RoleResponse;
import org.haba.habafx.entities.Permission;
import org.haba.habafx.entities.Role;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.repositories.PermissionRepository;
import org.haba.habafx.repositories.RoleRepository;
import org.haba.habafx.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserRoleService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    /**
     * Get all permission codes for a user
     * Returns all permissions if user is super admin
     */
    public Set<String> getUserPermissions(Integer userId) {
        // Use findByIdWithRolesAndPermissions to eagerly fetch roles and permissions
        User user = userRepository.findByIdWithRolesAndPermissions(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Super admin has all permissions
        if (Boolean.TRUE.equals(user.getIsSuperAdmin())) {
            return permissionRepository.findAll().stream()
                    .map(Permission::getCode)
                    .collect(Collectors.toSet());
        }

        // Get permissions from user's roles
        Set<String> permissions = new HashSet<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                if (Boolean.TRUE.equals(role.getIsActive()) && role.getPermissions() != null) {
                    for (Permission permission : role.getPermissions()) {
                        permissions.add(permission.getCode());
                    }
                }
            }
        }

        return permissions;
    }

    /**
     * Assign roles to a user
     */
    public void assignRolesToUser(Integer userId, Set<Integer> roleIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Set<Role> roles = roleIds.stream()
                .map(roleId -> roleRepository.findById(roleId)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + roleId)))
                .collect(Collectors.toSet());

        user.setRoles(roles);
        userRepository.save(user);
    }

    /**
     * Add a role to a user
     */
    public void addRoleToUser(Integer userId, Integer roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleId));

        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }
        user.getRoles().add(role);
        userRepository.save(user);
    }

    /**
     * Remove a role from a user
     */
    public void removeRoleFromUser(Integer userId, Integer roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        if (user.getRoles() != null) {
            user.getRoles().removeIf(role -> role.getId().equals(roleId));
            userRepository.save(user);
        }
    }

    /**
     * Get all roles assigned to a user
     */
    public List<RoleResponse> getUserRoles(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return List.of();
        }

        return user.getRoles().stream()
                .map(this::mapRoleToResponse)
                .collect(Collectors.toList());
    }

    private RoleResponse mapRoleToResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        response.setDescription(role.getDescription());
        response.setIsSystem(role.getIsSystem());
        response.setIsActive(role.getIsActive());
        response.setCreatedAt(role.getCreatedAt());
        response.setUpdatedAt(role.getUpdatedAt());

        // Map permissions
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            Set<PermissionResponse> permissionResponses = role.getPermissions().stream()
                    .map(this::mapPermissionToResponse)
                    .collect(Collectors.toSet());
            response.setPermissions(permissionResponses);
        } else {
            response.setPermissions(new HashSet<>());
        }

        return response;
    }

    private PermissionResponse mapPermissionToResponse(Permission permission) {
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
