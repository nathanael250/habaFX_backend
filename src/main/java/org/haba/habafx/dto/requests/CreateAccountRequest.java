package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.haba.habafx.enums.AccountCategory;

@Data
public class CreateAccountRequest {
    @NotBlank(message = "Account code is required")
    private String code;

    @NotBlank(message = "Account name is required")
    private String name;

    @NotNull(message = "Category is required")
    private AccountCategory category;

    private Integer parentId;
    private Integer currencyId;
    private Boolean isPostable = true;
    private Boolean isActive = true;
}


