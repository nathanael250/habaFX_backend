package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.haba.habafx.enums.IdType;

@Data
public class CreateClientRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "ID type is required")
    private IdType idType;

    @NotBlank(message = "ID number is required")
    private String idNumber;

    private String phone;
    private String nationality;
}


