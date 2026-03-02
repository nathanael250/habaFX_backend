package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String name;

    @Email(message = "Email should be valid")
    private String email;

    private Boolean isActive;
}


