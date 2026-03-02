package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class RoleResponse {
    private Integer id;
    private String name;
    private String description;
    private Boolean isSystem;
    private Boolean isActive;
    private Set<PermissionResponse> permissions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
