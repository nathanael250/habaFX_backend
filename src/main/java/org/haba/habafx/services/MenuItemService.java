package org.haba.habafx.services;

import org.haba.habafx.dto.responses.MenuItemResponse;
import org.haba.habafx.entities.MenuItem;
import org.haba.habafx.repositories.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final UserRoleService userRoleService;

    @Autowired
    public MenuItemService(MenuItemRepository menuItemRepository,
                           UserRoleService userRoleService) {
        this.menuItemRepository = menuItemRepository;
        this.userRoleService = userRoleService;
    }

    /**
     * Get menu items visible for the given user based on their permissions.
     */
    public List<MenuItemResponse> getMenuItemsForUser(Integer userId) {
        Set<String> permissions = userRoleService.getUserPermissions(userId);

        List<MenuItem> rootItems = menuItemRepository.findByParentIsNullAndIsActiveTrueOrderByOrderIndex();

        return rootItems.stream()
                .map(item -> mapMenuItemWithPermissions(item, permissions))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Recursively map a MenuItem to MenuItemResponse, filtering by permissions.
     * Returns null if neither the item nor any of its children are visible.
     */
    private MenuItemResponse mapMenuItemWithPermissions(MenuItem item, Set<String> permissions) {
        // Map children first
        List<MenuItemResponse> visibleChildren = item.getChildren() == null ? List.of() :
                item.getChildren().stream()
                        .filter(MenuItem::getIsActive)
                        .sorted(java.util.Comparator.comparing(
                                child -> child.getOrderIndex() == null ? 0 : child.getOrderIndex()))
                        .map(child -> mapMenuItemWithPermissions(child, permissions))
                        .filter(java.util.Objects::nonNull)
                        .collect(Collectors.toList());

        boolean hasPermission = item.getPermissionCode() == null
                || permissions.contains(item.getPermissionCode());
        boolean hasVisibleChildren = !visibleChildren.isEmpty();

        // If user has no permission for this item and none of its children are visible, hide it
        if (!hasPermission && !hasVisibleChildren) {
            return null;
        }

        MenuItemResponse response = new MenuItemResponse();
        response.setId(item.getId());
        response.setTitle(item.getTitle());
        response.setRoute(item.getRoute());
        response.setModule(item.getModule());
        response.setParentId(item.getParent() != null ? item.getParent().getId() : null);
        response.setIsReport(item.getIsReport());
        response.setPermissionCode(item.getPermissionCode());
        response.setIcon(item.getIcon());
        response.setOrderIndex(item.getOrderIndex());
        response.setIsActive(item.getIsActive());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());
        response.setChildren(visibleChildren);

        return response;
    }
}

