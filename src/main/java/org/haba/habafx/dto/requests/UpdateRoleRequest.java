package org.haba.habafx.dto.requests;

import lombok.Data;

import java.util.List;

@Data
public class UpdateRoleRequest {
    private String name;
    private String description;
    private Boolean isActive;
    private List<Integer> permissionIds; // Permission IDs to assign to this role
}
