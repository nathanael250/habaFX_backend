package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCreditorRequest {
    @NotBlank(message = "Name is required")
    private String name;

    private String contactInfo;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Account ID is required")
    private Integer accountId; // Expense account

    private String reason;

    private String description;

    private LocalDate dueDate;
}

