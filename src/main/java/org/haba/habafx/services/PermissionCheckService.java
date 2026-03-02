package org.haba.habafx.services;

import org.haba.habafx.entities.Permission;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.UnauthorizedException;
import org.haba.habafx.repositories.PermissionRepository;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionCheckService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private UserRoleService userRoleService;

    /**
     * Check if current user has a specific permission
     */
    public boolean hasPermission(String permissionCode) {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return false;
        }

        // Super admin has all permissions - check this first
        // Use Boolean.TRUE.equals to handle null cases properly
        Boolean isSuperAdmin = user.getIsSuperAdmin();
        if (Boolean.TRUE.equals(isSuperAdmin)) {
            return true;
        }

        // Get permissions from user's roles
        Set<String> userPermissions = userRoleService.getUserPermissions(user.getId());
        return userPermissions.contains(permissionCode);
    }

    /**
     * Check if current user has any of the specified permissions
     */
    public boolean hasAnyPermission(Collection<String> permissionCodes) {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return false;
        }

        // Super admin has all permissions
        if (Boolean.TRUE.equals(user.getIsSuperAdmin())) {
            return true;
        }

        Set<String> userPermissions = userRoleService.getUserPermissions(user.getId());
        return permissionCodes.stream().anyMatch(userPermissions::contains);
    }

    /**
     * Check if current user has all of the specified permissions
     */
    public boolean hasAllPermissions(Collection<String> permissionCodes) {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return false;
        }

        // Super admin has all permissions
        if (Boolean.TRUE.equals(user.getIsSuperAdmin())) {
            return true;
        }

        Set<String> userPermissions = userRoleService.getUserPermissions(user.getId());
        return userPermissions.containsAll(permissionCodes);
    }

    /**
     * Check permission and throw exception if user doesn't have it
     */
    public void checkPermission(String permissionCode) {
        if (!hasPermission(permissionCode)) {
            throw new UnauthorizedException("You do not have permission to perform this action: " + permissionCode);
        }
    }

    /**
     * Check if a specific user is a super admin
     */
    public boolean isSuperAdmin(Integer userId) {
        User user = SecurityUtils.getCurrentUser();
        return user != null && user.getId().equals(userId) && Boolean.TRUE.equals(user.getIsSuperAdmin());
    }

    /**
     * Check if current user is a super admin
     */
    public boolean currentUserIsSuperAdmin() {
        User user = SecurityUtils.getCurrentUser();
        return user != null && Boolean.TRUE.equals(user.getIsSuperAdmin());
    }
}
