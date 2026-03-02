package org.haba.habafx.dto.responses;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Integer id;
    private String name;
    private String email;
    private Boolean isSuperAdmin;
}
