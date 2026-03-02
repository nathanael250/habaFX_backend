package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateDebtorRequest {
    @NotNull(message = "Client name is required")
    @jakarta.validation.constraints.NotBlank(message = "Client name cannot be blank")
    private String clientName;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Account ID is required")
    private Integer accountId; // Revenue/Income account

    private String reason;

    private String description;

    private LocalDate dueDate;
}

