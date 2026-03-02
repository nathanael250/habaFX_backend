package org.haba.habafx.dto.responses;

import lombok.Data;

import java.util.Set;

@Data
public class CurrentUserResponse {
    private Integer id;
    private String name;
    private String email;
    private Boolean isSuperAdmin;
    private Boolean isActive;
    private Set<RoleResponse> roles;
    private Set<String> permissions; // Permission codes
}



