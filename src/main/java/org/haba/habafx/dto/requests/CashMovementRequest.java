package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.haba.habafx.enums.CashMovementType;

import java.math.BigDecimal;

@Data
public class CashMovementRequest {
    @NotNull(message = "Drawer ID is required")
    private Integer drawerId;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Movement type is required")
    private CashMovementType movementType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private String note;

    private String referenceType;
    private Integer referenceId;
}


