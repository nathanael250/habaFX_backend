package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayCreditorRequest {
    @NotNull(message = "Payment amount is required")
    @Positive(message = "Payment amount must be positive")
    private BigDecimal paymentAmount;

    private Integer drawerId;  // If paid from cash drawer

    private Integer bankAccountId;  // If paid from bank account

    private String notes;
}

