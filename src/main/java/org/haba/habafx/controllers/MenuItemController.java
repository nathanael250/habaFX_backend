package org.haba.habafx.controllers;

import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.MenuItemResponse;
import org.haba.habafx.services.MenuItemService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    @Autowired
    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    /**
     * Get menu items for the current authenticated user.
     * Items are filtered based on the user's permissions.
     */
    @GetMapping("/user")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getMenuItemsForCurrentUser() {
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }

        List<MenuItemResponse> items = menuItemService.getMenuItemsForUser(userId);
        return ResponseEntity.ok(ApiResponse.success(items));
    }
}

