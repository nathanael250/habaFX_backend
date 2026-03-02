package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddCurrencyCountRequest {
    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Actual closing amount is required")
    @PositiveOrZero(message = "Actual closing amount must be zero or positive")
    private BigDecimal actualClosing;

    private String notes;
}

