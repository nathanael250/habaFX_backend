package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdjustDrawerRequest {
    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;  // Can be positive (increase) or negative (decrease)

    @NotBlank(message = "Reason is required")
    private String reason;  // CORRECTION, SHORTAGE, OVERAGE, VOID, OTHER

    private String reference;  // Optional reference number

    private String note;  // Optional note explaining adjustment
}
