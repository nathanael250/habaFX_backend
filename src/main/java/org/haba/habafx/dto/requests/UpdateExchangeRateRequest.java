package org.haba.habafx.dto.requests;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UpdateExchangeRateRequest {
    private BigDecimal buyRate;
    private BigDecimal sellRate;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Boolean clearEffectiveTo; // Flag to clear effectiveTo (set to null)
    private Boolean isActive;
}
