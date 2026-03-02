package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.AccountCategory;

import java.time.LocalDateTime;

@Data
public class AccountResponse {
    private Integer id;
    private String code;
    private String name;
    private AccountCategory category;
    private Integer parentId;
    private String parentCode;
    private Integer currencyId;
    private String currencyCode;
    private Boolean isPostable;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


