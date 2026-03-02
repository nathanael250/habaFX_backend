package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateDrawerRequest {
    @NotBlank(message = "Drawer code is required")
    @Size(max = 50, message = "Drawer code must not exceed 50 characters")
    private String code;

    @NotBlank(message = "Drawer name is required")
    @Size(max = 100, message = "Drawer name must not exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Location must not exceed 100 characters")
    private String location;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private Boolean isActive = true;
}
