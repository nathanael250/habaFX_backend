package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.haba.habafx.enums.AccountCategory;

@Data
public class UpdateAccountRequest {
    @Size(max = 50, message = "Account code must not exceed 50 characters")
    private String code;

    @Size(max = 200, message = "Account name must not exceed 200 characters")
    private String name;

    private AccountCategory category;
    private Integer parentId;
    private Integer currencyId;
    private Boolean isPostable;
    private Boolean isActive;
}
