package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateExchangeRateRequest {
    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Buy rate is required")
    @Positive(message = "Buy rate must be positive")
    private BigDecimal buyRate;

    @NotNull(message = "Sell rate is required")
    @Positive(message = "Sell rate must be positive")
    private BigDecimal sellRate;

    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;

    private Boolean isActive = true;
}
