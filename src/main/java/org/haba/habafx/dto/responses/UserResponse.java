package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class UserResponse {
    private Integer id;
    private String name;
    private String email;
    private Boolean isSuperAdmin;
    private Boolean isActive;
    private Set<RoleResponse> roles;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
