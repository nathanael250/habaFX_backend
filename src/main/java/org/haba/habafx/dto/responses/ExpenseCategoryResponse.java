package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExpenseCategoryResponse {
    private Integer id;
    private String name;
    private String description;
    private Integer accountId;
    private String accountCode;
    private String accountName;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

