package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateRoleRequest {
    @NotBlank(message = "Role name is required")
    private String name;

    private String description;

    private Boolean isSystem = false;

    private Boolean isActive = true;

    private List<Integer> permissionIds; // Permission IDs to assign to this role
}
